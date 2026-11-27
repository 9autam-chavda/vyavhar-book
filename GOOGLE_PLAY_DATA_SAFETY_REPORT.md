# Google Play Console Data Safety Declaration Guide

**Application Name:** Vyavhar Book: Hisaab Kitab  
**Package Name:** `com.errorlab.vyavharbook`  
**Developer:** ErrorLabs  
**Target SDK:** 36 (Android 16) | **Min SDK:** 26 (Android 8.0)  
**Audit Date:** 26 November 2026  

---

## 1. Executive Summary & Code Inspection Baseline

Google Play Console requires developers to declare how their application collects, shares, and handles user data.

Based on inspection of the application source code, manifest, and dependencies:

1. **No Network Permissions in App Code:** `app/src/main/AndroidManifest.xml` does not declare `android.permission.INTERNET`.
2. **No Third-Party SDKs:** `app/build.gradle.kts` contains no networking libraries (Retrofit, OkHttp, Volley), no analytics SDKs (Firebase, Google Analytics), no advertising SDKs (AdMob), and no crash reporting SDKs.
3. **Local Storage:** All user-entered data (contacts, phone numbers, balances, transactions, events) is stored in a local SQLite database (`vyavhar_book_db`) in the app's internal sandbox.
4. **Distinction Between App Code & System Features:**
   * **App Code Transmission:** The application source code initiates zero network requests and transmits zero user data to developer or third-party servers.
   * **Android Auto Backup:** `android:allowBackup="true"` is enabled. The Android OS may back up the local database to the user's personal Google Drive storage according to OS settings.
   * **Manual Export:** Users can manually export JSON/PDF/CSV files via Storage Access Framework (SAF) to locations of their choice.

---

## 2. Recommended Data Safety Questionnaire Answers

Below are the recommended selections for the Google Play Console **Data Safety** form.

---

### Question 1: Does your app collect or share any of the required user data types?

* **Recommended Selection:** **No** *(NEEDS VERIFICATION on Play Console)*
* **Technical Reasoning:** 
  * Under Google Play's current Data Safety guidance, "collection" refers to transmitting user data off the device from the app to a server.
  * The application code does not transmit user data off-device (no network permissions, no server endpoints, no tracking SDKs).
  * Data transfer occurs only via Android OS Auto Backup (managed by the operating system to user's Google storage) or via user-initiated file export (SAF).
* **Developer Verification Required:** The developer must review Google Play Console's latest policy prompt regarding OS-level Auto Backup and user-initiated SAF export to confirm whether Play Console accepts "No data collected or shared by the app" for offline apps with Android Auto Backup enabled.

---

### Question 2: Is all of the user data collected by your app encrypted in transit?

* **Recommended Selection:** **N/A** (or **Yes** if required by Play Console form validation)
* **Technical Reasoning:** The application source code performs no network transmissions.

---

### Question 3: Do you provide a way for users to request that their data be deleted?

* **Recommended Selection:** **Yes**
* **Technical Reasoning:**
  * Users can delete individual khata transactions and ceremony entries in the app UI.
  * Users can delete contacts in the app UI (provided associated ceremony entries are deleted first).
  * Users can erase all local data from the device via Android System Settings (**Settings > Apps > Vyavhar Book > Storage > Clear Storage / Clear Data**).
  * Note: Account deletion request is not applicable because the app does not support user accounts or registration.

---

### Question 4: Does your app allow users to create an account?

* **Recommended Selection:** **No**
* **Technical Reasoning:** Vyavhar Book does not support user registration, account creation, or login.

---

## 3. Data Category Reference Table

If Google Play Console prompts for disclosures by category, refer to this factual table based on actual code inspection:

| Data Category | Specific Data Type | App Code Transmits Off-Device? | Storage / Processing Location | Notes & Source Code Evidence |
|---|---|---|---|---|
| **Personal Info** | Name | **No** | Local SQLite Room DB (`persons.name`) | Entered manually. Stored in internal sandbox. |
| **Personal Info** | Phone Number | **No** | Local SQLite Room DB (`persons.phone`) | Entered manually. No `READ_CONTACTS` permission requested. |
| **Financial Info** | User Financial Ledger / Balances | **No** | Local SQLite Room DB (`khata_transactions`, `entries`) | Processed locally for balance calculations. |
| **Contacts** | Contacts | **No** | N/A | App does not access device contact book. |
| **Location** | Location | **No** | N/A | No location APIs used. |
| **Device / Other IDs** | Device ID | **No** | N/A | No device identifiers collected. |
| **App Performance** | Crash Logs / Diagnostics | **No** | N/A | No crash reporting or telemetry SDKs. |
| **Files & Documents** | Files & Documents | **No** | User-selected destination via SAF | Generated only upon user manual export action (JSON/PDF/CSV). |

---

## 4. Manual Verification Checklist for Developer

- [ ] **Privacy Policy URL:** Host [PRIVACY_POLICY.md](file:///C:/Users/ASUS/AndroidStudioProjects/VyavharBook/PRIVACY_POLICY.md) on a public HTTPS URL and enter it in Google Play Console.
- [ ] **Account Deletion Section:** In Play Console, specify that the app **does not support account creation**.
- [ ] **Data Safety Submission:** Verify Play Console questionnaire options against current Play Store policy regarding OS Auto Backup.
