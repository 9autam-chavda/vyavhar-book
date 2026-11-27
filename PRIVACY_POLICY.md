# Privacy Policy for Vyavhar Book: Hisaab Kitab

**Effective Date:** 26 November 2026  
**Application Name:** Vyavhar Book: Hisaab Kitab  
**Package Name:** `com.errorlab.vyavharbook`  
**Developer / Brand:** ErrorLabs  
**Contact Email:** [9autamchavda@gmail.com](mailto:9autamchavda@gmail.com)  

---

## 1. Introduction and Scope

This Privacy Policy describes how **Vyavhar Book: Hisaab Kitab** ("the Application"), developed by **ErrorLabs**, handles data. Vyavhar Book is an Android application designed for personal khata (ledger) management and ceremony gift/cash entry tracking.

This policy applies strictly to the Vyavhar Book Android application. It details what data is entered by the user, where and how that data is stored locally on the device, how manual exports and system backups operate, and the limitations of these mechanisms.

---

## 2. Developer Identity and Contact Details

* **Developer Name:** ErrorLabs  
* **Support Email:** [9autamchavda@gmail.com](mailto:9autamchavda@gmail.com)  
* **Platform:** Android  

---

## 3. Information You Enter

Vyavhar Book processes data that you manually input into the Application. The Application does not automatically harvest personal information, background telemetry, or device identifiers.

Data types entered by users include:

* **Contact Details:** Customer/person names, phone numbers, villages or cities, personal relationship labels, and custom notes.
* **Ledger Transactions:** Transaction amounts (in Rupees/Paise), transaction direction (You Gave / You Received), opening balances, transaction dates, and transaction descriptions.
* **Event Records:** Event titles, event dates, event types (e.g., Wedding, Engagement, Birthday), cash gift amounts, and non-cash gift descriptions.

---

## 4. How Information Is Used

Data entered into Vyavhar Book is processed locally on your device for the following core application functions:

* Calculating net outstanding balances (Lena/Dena) for contacts.
* Summarizing total cash and gift entries for registered events.
* Providing searchable lists of contacts, ledger histories, and event logs.
* Formatting manual export files (JSON, PDF, CSV) when initiated by you.

---

## 5. Local Database Storage

* **Local Storage:** All application data is stored locally on your device in a SQLite database managed by Android's Room Persistence Library (`vyavhar_book_db`).
* **Storage Path:** The database resides in the Application's private internal sandbox directory (`/data/data/com.errorlab.vyavharbook/databases/`).
* **Storage Protection:** Access to internal app storage is restricted by standard Android operating system sandboxing. The Application does not encrypt the local database file at rest.

---

## 6. Manual Data Export and Import (JSON, PDF, CSV)

The Application provides user-initiated export and import functionality via Android's Storage Access Framework (SAF):

* **JSON Backup Export:** You can export your full database (events, contacts, transactions) into a JSON backup file (`VyavharBook_Backup_YYYYMMDD_HHMM.json`).
* **PDF & CSV Document Export:** You can export specific event entries as formatted PDF or CSV documents.
* **File Locations:** Exported files are written to destination folders selected by you via the Android system file picker (such as Documents, Downloads, or connected cloud drives).
* **Format & Security:** Exported JSON, PDF, and CSV files are **unencrypted plain-text files** containing the names, phone numbers, and transaction details you entered. Once exported, these files exist outside the Application's internal sandbox. You are responsible for managing, storing, and securing exported files.
* **JSON Restoration:** Restoring a backup replaces current database records with the contents of the selected JSON backup file.

---

## 7. Android Automatic Backup

* **OS-Managed Backup:** Vyavhar Book has Android Automatic Backup enabled (`android:allowBackup="true"`).
* **Backup Destination:** If backup is enabled in your device settings, the Android operating system may automatically back up internal app data—including the local SQLite database (`vyavhar_book_db`) and user interface preferences—to your private Google Drive account.
* **App-Controlled vs. OS-Managed:** The Application code itself does not perform network transmissions or transmit data to external servers. However, Android Auto Backup is managed by the Android OS and your Google Account configuration.
* **User Control:** You can manage or disable automatic app backups through your device settings under **Settings > System > Backup** or **Settings > Google > Backup**.

---

## 8. Data Transmission and Network Permissions

* **No Network Permission in Manifest:** The Application's manifest (`AndroidManifest.xml`) does not declare the `android.permission.INTERNET` permission.
* **No Network Code or Dependencies:** The Application source code and build dependencies contain no networking clients, remote API integration, or HTTP transmission logic.
* **Off-Device Transfer:** Application code does not transmit data off-device. Off-device data transfer only occurs if you explicitly share an exported file via an external app (e.g., email or messaging) or if the Android OS executes Auto Backup.

---

## 9. Data Sharing

* **No Developer Data Collection or Sale:** ErrorLabs does not operate servers for this app, does not collect user data from the app, and does not sell, rent, or trade user data.
* **Third-Party Services:** The Application does not integrate third-party SDKs for remote data processing.

---

## 10. Advertising and Analytics

* **No Ads:** The Application contains no advertising SDKs or ad displays.
* **No Analytics or Crash Reporting:** The Application contains no third-party analytics, tracking, or crash-reporting SDKs.

---

## 11. Data Retention and App Uninstallation

* **Local Storage Retention:** Data stored in the local database remains on your device as long as the Application remains installed.
* **App Uninstallation:** Uninstalling the Application removes its internal storage directory and local SQLite database from the device.
* **Post-Uninstallation Backup Retention:** If Android Auto Backup was active prior to uninstallation, a backup snapshot of your data may remain stored in your Google Drive cloud storage. Reinstalling the Application on the same or another device linked to the same Google Account may restore the previously backed-up database.
* **Exported Files:** Files exported manually (JSON, PDF, CSV) to public storage remain on your device or cloud storage until you manually delete them.

---

## 12. Data Deletion and User Controls

You can manage and delete data using the following options:

* **Individual Record Deletion:** You can delete individual khata ledger transactions and ceremony entries within the Application UI.
* **Contact Deletion:** You can delete contacts within the Application UI. *(Note: If a contact has associated ceremony event entries, those ceremony entries must be deleted first before the contact can be removed).*
* **Complete App Data Reset:** The Application does not contain an in-app "Delete All Data" or "Reset App" button. To erase all local data from the device, navigate to Android system settings: **Settings > Apps > Vyavhar Book > Storage > Clear Data / Clear Storage**.
* **Account Deletion:** Account deletion is not applicable because Vyavhar Book does not support user accounts, registration, or online profiles.

---

## 13. Security Limitations

* **Plain-Text Exports:** Exported JSON, PDF, and CSV files are unencrypted text documents. Exercise caution when sharing or storing exported files.
* **Local Sandbox Reliance:** Data protection at rest relies on standard Android operating system app sandboxing. The local database is not independently encrypted at rest by the app.

---

## 14. Children's Privacy

Vyavhar Book is a general utility app for financial record-keeping. The Application does not knowingly collect or solicit personal information from children. Data entered locally on a device can be managed or cleared at any time via in-app tools or device storage settings.

---

## 15. Changes to This Privacy Policy

This Privacy Policy may be updated to reflect changes in application functionality, Android platform requirements, or legal standards. Updated versions will be published with a revised "Effective Date".

---

## 16. Contact Information

For questions or feedback regarding this Privacy Policy:

* **Developer:** ErrorLabs  
* **Support Email:** [9autamchavda@gmail.com](mailto:9autamchavda@gmail.com)  
