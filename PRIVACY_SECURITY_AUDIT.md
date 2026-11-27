# Technical Privacy & Security Audit Report

**Application Name:** Vyavhar Book: Hisaab Kitab  
**Package Name:** `com.errorlab.vyavharbook`  
**Developer:** ErrorLabs  
**Platform:** Android (Java)  
**Min SDK:** 26 | **Target SDK:** 36 | **Compile SDK:** 36  
**Audit Date:** 26 November 2026  

---

## 1. Executive Summary

A comprehensive privacy and security inspection was conducted on **Vyavhar Book: Hisaab Kitab** (`com.errorlab.vyavharbook`). The codebase—including `app/src/main/AndroidManifest.xml`, `app/build.gradle.kts`, Java source files, Room database entities, DAOs, utility classes, and layout files—was reviewed.

### Key Technical Observations:
1. **No Network Permission in Manifest:** `app/src/main/AndroidManifest.xml` does not declare `android.permission.INTERNET`.
2. **No Network or Tracking SDK Dependencies:** `app/build.gradle.kts` contains no networking libraries (such as Retrofit or OkHttp), no analytics SDKs (such as Firebase Analytics), no advertising SDKs, and no crash reporting SDKs.
3. **Local Room Storage:** User data is stored locally on the device in a SQLite database (`vyavhar_book_db`) managed by Room.
4. **Android Auto Backup Enabled:** `android:allowBackup="true"` is set in `AndroidManifest.xml`.
5. **Manual Export Mechanisms:** Manual JSON, PDF, and CSV exports are executed via Storage Access Framework (SAF) to user-selected file locations.

---

## 2. Detailed Technical Audit by Subsystem

### 2.1 Database & Local Data Storage
* **Implementation:** SQLite via Room (`AppDatabase.java`).
* **Database File:** `vyavhar_book_db` located in internal app sandbox (`/data/data/com.errorlab.vyavharbook/databases/`).
* **Schema Version:** Version 2.
* **Entities & Fields:**
  * `PersonEntity` (`persons` table): `id`, `name`, `nameNorm`, `village`, `relation`, `phone`, `notes`.
  * `EventEntity` (`events` table): `id`, `name`, `type`, `dateMillis`, `isMine`, `notes`, `createdAt`.
  * `EntryEntity` (`entries` table): `id`, `eventId`, `personId`, `amount`, `isGift`, `giftDescription`, `direction`, `note`, `createdAt`.
  * `KhataTransactionEntity` (`khata_transactions` table): `id`, `personId`, `amountPaise`, `type`, `balanceDeltaPaise`, `dateMillis`, `description`, `legacyLabel`, `createdAt`, `updatedAt`.
* **Security at Rest:** Data is stored in standard SQLite format without application-level encryption at rest. Protection relies on Android operating system app sandboxing.

---

### 2.2 Manual Export, Import, and Storage Access Framework (SAF)
* **JSON Backup Export (`BackupUtils.java`):**
  * Invoked in `SettingsActivity.java` via `ActivityResultContracts.CreateDocument("application/json")`.
  * Serializes database tables into a `BackupData` object using `GsonBuilder().setPrettyPrinting().create().toJson(data)`.
  * Output format: **Unencrypted plain-text JSON**.
* **JSON Restoration (`BackupUtils.java`):**
  * Invoked in `SettingsActivity.java` via `ActivityResultContracts.OpenDocument()`.
  * Parses input stream using `Gson().fromJson()`.
  * Executes full database replacement inside a Room transaction (`db.entryDao().deleteAll()`, `db.eventDao().deleteAll()`, `db.personDao().deleteAll()`, followed by inserting restored lists).
* **PDF & CSV Export (`ExportUtils.java`):**
  * Invoked in `EventDetailActivity.java` via SAF launchers.
  * `exportEventToPdf()` writes event details and entry tables to PDF using Android `PdfDocument`.
  * `exportEventToCsv()` writes UTF-8 BOM CSV text files.

---

### 2.3 Android Auto Backup Analysis
* **Manifest Configuration:** `app/src/main/AndroidManifest.xml` sets `android:allowBackup="true"` on `<application>`.
* **XML Backup Files Inspection:**
  * `app/src/main/res/xml/backup_rules.xml` contains `<full-backup-content></full-backup-content>`.
  * `app/src/main/res/xml/data_extraction_rules.xml` contains `<data-extraction-rules><cloud-backup></cloud-backup></data-extraction-rules>`.
* **Current Behavior:** The XML files contain empty rule tags. In `AndroidManifest.xml`, `android:fullBackupContent` and `android:dataExtractionRules` attributes are omitted from `<application>`.
* **Impact & Requirement Alignment:** Under Android's default Auto Backup behavior, `vyavhar_book_db` and shared preferences are backed up to the user's Google Drive. This matches the developer's requirement to keep Auto Backup enabled and retain Room database data in backups.

---

### 2.4 Data Deletion Audit
* **Individual Record Deletion:**
  * Khata transactions: `KhataTransactionDao.deleteById(transactionId)` called from `PersonDetailActivity.java`.
  * Event entries: `EntryDao.delete(entry)` called from `EventDetailActivity.java`.
* **Person Deletion & Legacy Entry Constraint:**
  * `PersonDetailActivity.java` checks `entryDao.getEntryCountForPersonSync(personId)`.
  * If `legacyCount > 0`, deletion is blocked with a dialog ("Cannot delete person"). The user must delete associated ceremony entries first.
  * If `legacyCount == 0`, `personDao.delete(person)` is executed. Foreign key `onDelete = ForeignKey.CASCADE` automatically removes linked `khata_transactions`.
* **Complete App Reset:**
  * No in-app "Delete All Data" button exists in the code.
  * Complete data removal occurs when the user clears app storage via Android Settings (**Settings > Apps > Vyavhar Book > Storage > Clear Data**).
* **Account Deletion:**
  * Not applicable; the app contains no user accounts or registration.

---

## 3. Privacy & Security Findings & Recommendations

---

### [MEDIUM SEVERITY]

#### Finding M-1: Unencrypted Plain-Text JSON Exports
* **Location:** `app/src/main/java/com/example/vyavharbook/util/BackupUtils.java` (Line 38)
* **Technical Evidence:** `BackupUtils.exportBackup()` serializes contacts, phone numbers, transaction amounts, opening balances, and event notes to plain-text JSON (`Gson.toJson()`).
* **Impact:** If an exported JSON file is stored in public storage or shared over insecure channels, sensitive financial ledger data could be read by unauthorized persons or other apps with storage access.
* **Recommended Action:** Disclose in the Privacy Policy that exported backup files are plain-text documents. (Optional future feature: add password-protected encryption for exports).

#### Finding M-2: Deletion Restriction for Contacts with Ceremony Entries
* **Location:** `app/src/main/java/com/example/vyavharbook/ui/PersonDetailActivity.java` (Line 144)
* **Technical Evidence:** `confirmDelete()` blocks deletion if `legacyCount > 0`.
* **Impact:** Users cannot delete a contact without manually removing all ceremony entries for that person first.
* **Recommended Action:** Improve user guidance in the UI prompt or provide an option to delete a contact along with associated ceremony entries.

---

### [LOW SEVERITY]

#### Finding L-1: Unlinked Backup Rules XML Attributes in Manifest
* **Location:** `app/src/main/AndroidManifest.xml` (Line 5)
* **Technical Evidence:** `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml` exist in the project structure, but are not linked via attributes in `AndroidManifest.xml`.
* **Impact:** Adding `android:fullBackupContent="@xml/backup_rules"` and `android:dataExtractionRules="@xml/data_extraction_rules"` to `<application>` brings the manifest into explicit alignment with the XML files while preserving Auto Backup for Room database files (`vyavhar_book_db`).
* **Recommended Action:** Update `<application>` in `AndroidManifest.xml` to include the XML references while keeping `android:allowBackup="true"`.

#### Finding L-2: Absence of In-App Privacy Policy Link
* **Location:** `app/src/main/java/com/example/vyavharbook/ui/SettingsActivity.java`
* **Technical Evidence:** `SettingsActivity` provides language, theme, backup, and restore options, but no link to the Privacy Policy.
* **Impact:** Google Play policy guidelines recommend an accessible Privacy Policy link within the app.
* **Recommended Action:** Add a menu item in `SettingsActivity` opening the hosted Privacy Policy URL.

---

## 4. Manual Verification Checklist for Developer

Before publishing **Vyavhar Book: Hisaab Kitab** on Google Play Store:

- [ ] **1. Host Privacy Policy Online:** Upload [PRIVACY_POLICY.md](file:///C:/Users/ASUS/AndroidStudioProjects/VyavharBook/PRIVACY_POLICY.md) to a public HTTPS URL.
- [ ] **2. Update Google Play Console:** Enter the Privacy Policy URL under **App Content > Privacy Policy**.
- [ ] **3. Set Account Deletion Disclosure:** Select "App does not support account creation" in Play Console.
- [ ] **4. Complete Data Safety Section:** Review [GOOGLE_PLAY_DATA_SAFETY_REPORT.md](file:///C:/Users/ASUS/AndroidStudioProjects/VyavharBook/GOOGLE_PLAY_DATA_SAFETY_REPORT.md) and submit questionnaire choices.
- [ ] **5. Optional Manifest Alignment:** Add `android:fullBackupContent="@xml/backup_rules"` and `android:dataExtractionRules="@xml/data_extraction_rules"` to `<application>` in `AndroidManifest.xml`.
- [ ] **6. In-App Policy Link:** Add a Privacy Policy link inside `SettingsActivity`.
