# Single Entry Bookkeeping (`SEB_VERSION_1`) — Functionalities Specification

> **Read-Only Reference Document**  
> Package: `com.application` (`com.application.frontend`, `com.application.backend`, `com.application.db`, `com.application.adapter`)

---

## 1. Overview

Single Entry Bookkeeping (`Book Keeping`) is an offline Android application for tracking **Business Partners** and **Single-Entry Debit/Credit Transactions** per partner, protected by a local application password and backed by a local SQLite database (`SEB_VERSION_1.DB`).

---

## 2. Application Screens & User Flows

### 2.1 Password Gate (`com.application.frontend.password` — Launcher Activity)
- **Layout:** `res/layout/password.xml`
- **First-Time Setup (no password stored in `SEBPASSWORD`):**
  - Displays **Enter Password**, **Re-enter Password**, and **Ok** (`btn_confirm`).
  - Validates that the password is non-empty (`"Enter a password"`) and both fields match (`"Passwords are not matching."`).
  - Saves the password via `SEBPASSWORD.setPassword(String)` and launches `MainActivity`, finishing the password screen.
- **Returning User (password exists in `SEBPASSWORD`):**
  - Displays **Enter Password** (`password_match`), **Ok** (`btn_checkpassword_match`), and **Unlock with Face, Touch or Pattern** (`btn_biometric_unlock`).
  - **Forced Biometric / Device Credential Auth (`BiometricAuthHelper`):** When the device supports Face, Fingerprint (Touch), or Device Pattern/PIN (`BIOMETRIC_STRONG | BIOMETRIC_WEAK | DEVICE_CREDENTIAL`), the app automatically triggers `BiometricPrompt` on launch as an alternative to typing the app password.
  - Validates the input against the stored password via `SEBPASSWORD.validatePassword(String)` when using password fallback.
  - On match (`0`) or successful biometric/pattern auth, opens `MainActivity` and finishes the password screen.
  - On mismatch, shows `"Password incorrect. Enter Password again"` and clears the input field.

### 2.2 Home Dashboard (`com.application.frontend.MainActivity`)
- **Layout:** `res/layout/activity_main.xml`
- **Actions:**
  - **Create Business Partner** (`btn_create_bp`) → opens `AddBusinessPartner`.
  - **Display Business Partners** (`btn_display_all_bp`) → opens `ViewBusinessPartner`.
  - **Google Drive Backup & Restore** (`btn_backup_sync`) → opens `BackupSyncActivity`.

### 2.3 Add / Edit Business Partner (`com.application.frontend.AddBusinessPartner`)
- **Layout:** `res/layout/addbusinesspartner.xml`
- **Inputs:**
  - **Name** (`txt_name`) — required; validated non-empty (`"Please enter name"`).
  - **City** (`txt_city`) — required in UI validation (`"Please enter city"`).
  - **Comment** (`txt_comment`) — optional multi-line note.
- **Modes:**
  - **Create Mode:** inserts a new record via `BusinessPartner.createBusinessPartner(name, city, comment)`.
  - **Edit Mode (`Edit=true` extra):** pre-populates `Name`, `City`, and `Comment` from intent extras and updates the existing record via `BusinessPartner.updateBusinessPartner(name, city, comment, bpnumber)`.
- **Completion:** navigates to `ViewBusinessPartner` and finishes the current activity.

### 2.4 Business Partners Directory (`com.application.frontend.ViewBusinessPartner`)
- **Layout:** `res/layout/viewbusinesspartner.xml`
- **List & Filtering:**
  - Queries all partners sorted alphabetically by `NAME` via `BusinessPartner.getAllBusinessPartners(Context)` and displays them in `ListView` (`bpList`) with text filtering enabled (`setTextFilterEnabled(true)`).
  - Search button (`btn_enablesearch`) toggles the soft keyboard for list filtering.
- **Tap Interaction:**
  - Clicking a partner opens `BPTransaction`, passing `BPNUMBER` and `NAME`.
- **Long-Press Context Menu (`R.array.menuItems`: `Edit`, `Delete`):**
  - **Edit:** launches `AddBusinessPartner` in edit mode with the partner's `BPNUMBER`, `NAME`, `CITY`, and `COMMENT`.
  - **Delete:** prompts confirmation (`"Confirm Delete..."` / `"Are you sure you want delete this?"`) and on **YES** calls `BusinessPartner.deleteBusinessPartner(bpNumber, context)`, removing both the partner row and all associated transactions, then refreshes the list.
- **Options Menu (`res/menu/main.xml`):**
  - **New (`action_new`):** opens `AddBusinessPartner`.
  - **Contacts (`action_contacts`):** launches the device contacts picker (`Intent.ACTION_PICK`) and displays the selected contact's name and phone number in a toast.
  - **Mark (`action_mark`) / Settings (`action_settings`):** menu placeholders.

### 2.5 Business Partner Transactions & Ledger (`com.application.frontend.BPTransaction`)
- **Layout:** `res/layout/bptransaction.xml` (row item: `res/layout/bptransaction_list.xml`; edit dialog: `res/layout/transaction_edit.xml`)
- **Balance Summary (`CustomerValue`):**
  - Calculates net balance across all transactions for the selected Business Partner (`DEBIT` adds to balance, `CREDIT` subtracts from balance) and displays `"<Partner Name> Owes <netAmount>"` (or `"<Partner Name> Owes 0"` when no transactions exist).
- **Add Transaction:**
  - **Amount (`trasactionValue`):** numeric decimal input (`numberDecimal`). Empty input is ignored.
  - **Date Picker (`Date`):** opens a `DatePickerDialog` (`PickDate`) to pick a custom transaction date; defaults to the current timestamp if no date is chosen.
  - **Debit (`btn_debit`):** records a `DEBIT` (`TransactionType.DEBIT = 1`) transaction via `BusinessPartner.enterDebit(...)`, resets the picked date, and refreshes the ledger.
  - **Credit (`btn_credit`):** records a `CREDIT` (`TransactionType.CREDIT = 2`) transaction via `BusinessPartner.enterCredit(...)`, resets the picked date, and refreshes the ledger.
- **Transaction List (`transactionList` via `TransactionAdapter`):**
  - Ordered by `TTIMESTAMP DESC`.
  - Displays Debit amount + date (`YYYY-MM-DD`) on the left, or Credit amount + date (`YYYY-MM-DD`) on the right.
- **Long-Press Context Menu (`Edit`, `Delete`):**
  - **Edit:** opens `R.layout.transaction_edit` dialog pre-filled with the current amount and updates the transaction amount via `Transaction.editBPTransaction(bpNumber, tNumber, newAmount, context)`.
  - **Delete:** prompts confirmation (`"Confirm Delete..."`) and deletes the specific transaction via `Transaction.deleteBPTransaction(bpNumber, tNumber, context)`.

---

## 3. Core Backend & Database Architecture

### 3.1 SQLite Database (`com.application.db.SQLOpenHelper` & `DBOperation`)
- **Database Name:** `SEB_VERSION_1.DB` (Version `3`)
- **Tables:**
  1. **`BUSINESSPARTNER`**: `BPNUMBER` (INTEGER PK AUTOINCREMENT), `NAME` (VARCHAR(25) NOT NULL), `CITY` (VARCHAR(25)), `COMMENT` (TEXT)
  2. **`BPTRANSACTION`**: `TNUMBER` (INTEGER PK AUTOINCREMENT), `BPNUMBER` (INTEGER NOT NULL), `TTYPE` (INTEGER NOT NULL — `1` Debit / `2` Credit), `AMOUNT` (NUMERIC(13,2) NOT NULL), `TTIMESTAMP` (TIMESTAMP NOT NULL), `COMMENT` (TEXT)
  3. **`SEBPASSWORD`**: `PASSWORD` (VARCHAR(25) PRIMARY KEY)
- **`DBOperation`:** wraps `SQLOpenHelper` to provide `openWrite()`, `openRead()`, `close()`, `executeInsert(...)`, `executeDelete(...)`, `executeUpdate(...)`, `executeSelect(table, ...)`, and `executeSelect(sql, args)`.

### 3.2 Domain Models & Adapters (`com.application.backend`, `com.application.adapter`)
- **`SEBPASSWORD`:** `setPassword(String)`, `validatePassword(String)`, `hasPassword()`.
- **`BusinessPartner`:** `createBusinessPartner(...)`, `updateBusinessPartner(...)`, `deleteBusinessPartner(...)`, `getAllBusinessPartners(Context)`, `enterDebit(...)`, `enterCredit(...)`, `getAllTransaction(Context)`, getters/setters (`bpnumber`, `name`, `city`, `comment`).
- **`Transaction`:** `createTransaction()`, `deleteBPTransaction(...)`, `editBPTransaction(...)`, `returnBPTransaction(int, Context)`, getters/setters (`tNumber`, `bpNumber`, `ttype`, `amount`, `ttimestamp`, `timestampString`, `comment`).
- **`TransactionType`:** enum `DEBIT(1)`, `CREDIT(2)`.
- **`TransactionAdapter`:** `RecyclerView.Adapter` rendering Debit/Credit amounts and dates in `bptransaction_list.xml`.
- **`BPAdapter`:** `RecyclerView.Adapter` rendering Business Partner cards (`item_business_partner.xml`) with live search filtering.

---

## 4. Google Drive Backup & Password-Protected Restore (`com.application.backup`)

### 4.1 Encrypted Backup Format (`BackupCrypto` & `BackupManager`)
- Exports `SEBPASSWORD`, `BUSINESSPARTNER`, and `BPTRANSACTION` tables into a versioned JSON snapshot.
- Encrypts the snapshot using **AES-256-GCM** with a key derived from the app password via **PBKDF2WithHmacSHA256** (65,536 iterations, 16-byte random salt, 12-byte random IV), wrapped in `SEB_BACKUP_V1` envelope format.

### 4.2 2-Hour Periodic Sync & Google Drive Storage (`DriveBackupWorker`, `BackupScheduler`, `GoogleDriveRestClient`)
- Uses `GoogleSignIn` (`drive.appdata` scope) and Google Drive REST API v3 (`appDataFolder`, file `seb_backup.enc`) to create or update the encrypted backup.
- `BackupScheduler` registers a unique `WorkManager` `PeriodicWorkRequest` running every **2 hours** whenever network connectivity is available (`NetworkType.CONNECTED`).

### 4.3 Password-Protected Restore (`BackupSyncActivity`)
- Accessible from `MainActivity` (`btn_backup_sync`) and `ViewBusinessPartner` menu (`action_settings`).
- **Backup Now** triggers immediate encrypted upload to Google Drive.
- **Restore from Google Drive** requires entering and validating the app password (`dialog_password_confirm.xml`) before downloading, decrypting (`BackupManager.restoreFromEncryptedBackup`), and atomically refreshing the local SQLite database.
