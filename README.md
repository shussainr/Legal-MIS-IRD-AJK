# AJK Court Case Manager (Android)

This is a production-ready Android application for lawyers and legal clerks in Azad Jammu & Kashmir (AJK).

## Features
- **AJK Court Hierarchy**: Categorize and filter cases by AJK Shariat Court, High Court, Supreme Court, etc.
- **Case Management**: Track case numbers, titles, judges, dates, and status.
- **Document Attachments**: Securely upload PDF documents, Gallery images, and Camera captures.
- **Local Storage**: Uses Room Database for offline-first data management.
- **Modern UI**: Built with Jetpack Compose following Material 3 design.

## Technical Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Database**: Room
- **Architecture**: MVVM + Clean Architecture
- **Navigation**: Compose Navigation

## Build Instructions
1. Open this project in **Android Studio**.
2. Ensure you have the **Android SDK 36** installed.
3. Sync Project with Gradle Files.
4. Run on an Emulator or Physical Device (API 26+).

## File Structure
- `app/src/main/java/com/ajklaw/casemanager/data`: Room Database, Entities, and DAOs.
- `app/src/main/java/com/ajklaw/casemanager/model`: Enums and data models.
- `app/src/main/java/com/ajklaw/casemanager/repository`: Case repository for data access.
- `app/src/main/java/com/ajklaw/casemanager/ui/viewmodel`: ViewModels for state management.
- `app/src/main/java/com/ajklaw/casemanager/ui`: Jetpack Compose screens.
- `app/src/main/AndroidManifest.xml`: App configuration and permissions.

## Permissions
- Camera (for document scanning)
- Read Media Images (for gallery access)
