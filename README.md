# Afya Bora Clinic Patient Register

An Android application built with Java and Firebase Cloud Firestore for **Afya Bora Health Centre** to replace manual paper-based patient registers with a centralized, real-time digital register accessible across reception and ward devices.

## Project Overview

Paper registers at Afya Bora Health Centre often lead to lost records and a lack of real-time visibility between reception staff and hospital wards. This prototype provides a clean, single-screen Android application backed by **Cloud Firestore** so that patient registrations, ward assignments, and admission statuses stay synchronized across every connected device in real time.

## Features

* **Patient Registration (Create):** Registers new patients with strict client-side validation (`Patient ID` format `P0001`, full name length, gender selection, age range `0–120`, 10-digit Kenyan phone numbers starting with `07` or `01`, ward selection, and admission status) and prevents overwriting existing patient IDs.

* **Real-Time Patient Register (Read):** Displays all registered patients in a `RecyclerView` powered by Firestore's `addSnapshotListener`, updating automatically across devices without manual refreshing.

* **Quick Lookup:** Searches patients by `Patient ID` (or by tapping any item in the list) to populate the form fields for quick review or editing.

* **Record Updates (Update):** Updates a patient's phone number, assigned ward (`Outpatient`, `Maternity`, `Paediatrics`, `Surgical`), and admission status (`SwitchCompat`).

* **Safe Deletion (Delete):** Prompts staff with an `AlertDialog` confirmation before permanently deleting a patient record.

* **Ward & Admission Filtering:** Includes a ward filter `Spinner` (`whereEqualTo("ward", ...)`) and a **"Show admitted only"** `SwitchCompat` (`whereEqualTo("admitted", true)`) for quick ward-level views.

* **Offline Support & Security Rules:** Leverages Firestore's built-in offline cache for uninterrupted data entry during network drops and enforces server-side Firestore Security Rules validating non-empty names and valid age bounds (`0–120`).

## Tech Stack

* **Language:** Java

* **UI Components:** AndroidX (`NestedScrollView`, `RecyclerView`, `CardView`, `SwitchCompat`, `Spinner`, `RadioGroup`, `AlertDialog`)
* **Backend / Database:** Firebase Cloud Firestore

* **Minimum SDK:** API 26 (Android 8.0)

## Firestore Data Model (`patients` collection)

Each document uses the validated `patientId` (e.g., `P0001`) as its Document ID:

| Field | Type | Description | Validation Rule |
| :--- | :--- | :--- | :--- |
| `patientId` | `String` | Unique document identifier | `P` followed by 4 digits (e.g., `P0001`) |
| `fullName` | `String` | Patient's full name | Required, at least 3 characters |
| `gender` | `String` | Patient's gender | `Female` or `Male` |
| `age` | `Number` | Patient's age in years | Integer between `0` and `120` |
| `phone` | `String` | Contact phone number | 10 digits starting with `07` or `01` |
| `ward` | `String` | Assigned hospital ward | `Outpatient`, `Maternity`, `Paediatrics`, or `Surgical` |
| `admitted` | `Boolean` | Current admission status | `true` if admitted, `false` otherwise |

## Setup & Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/<your-username>/ClinicPatientRegister.git
   ```
2. **Open in Android Studio:**
   Open the `ClinicPatientRegister` folder in Android Studio and allow Gradle to sync dependencies.
3. **Connect Firebase:**

   * Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
     
   * Register an Android app with package name `com.example.clinicpatientregister`.

   * Download `google-services.json` and place it inside the `app/` directory.

   * Enable **Cloud Firestore** and configure the security rules for the `patients` collection.
5. **Run the App:**
   Build and run the project on an Android emulator or physical device (API 26+).

## Disclaimer

All patient records used during development and testing are strictly fictitious.
