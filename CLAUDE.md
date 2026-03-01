# CLAUDE.md — autokabala-listener

This file provides guidance for AI assistants (and developers) working in this repository.

## Project Overview

**AutoKabalaListener** is an Android app that automates receipt generation via the iCount API.
It listens for payment screenshots shared from apps like Bit or Paybox, uses on-device OCR to
extract the sender's name and payment amount, then creates a receipt in iCount.

## Tech Stack

| Layer        | Library / Tool                          |
|--------------|-----------------------------------------|
| UI           | Jetpack Compose + Material 3            |
| Language     | Kotlin with Coroutines & Flow           |
| Networking   | Ktor (Android engine + JSON plugin)     |
| Local DB     | Room (KSP-generated DAOs)              |
| OCR          | Google ML Kit Text Recognition v2       |
| Build        | AGP 8.3.2, Gradle 8.7, Kotlin 1.9.23  |

## Key Architecture Decisions

### ML Kit Hebrew OCR

`com.google.mlkit:text-recognition-hebrew` **does not exist** as an official artifact.
The class `HebrewTextRecognizerOptions` is not part of any ML Kit release.

The correct dependency is the standard on-device recogniser:

```
com.google.mlkit:text-recognition:16.0.0   (resolves from google() Maven repo)
```

Hebrew characters (U+05D0–U+05EA) present in payment screenshots are extracted
via regex post-processing on the raw OCR text blocks. This works reliably for
mixed Hebrew/numeric content found in Bit and Paybox notifications.
See `PaymentOcrParser.kt` for the implementation.

### Share Intent Flow

1. User shares a screenshot from Bit / Paybox via the Android share sheet.
2. `MainActivity` receives `ACTION_SEND` (image/* MIME) in `onCreate` or `onNewIntent`.
3. The image URI is passed to `MainViewModel.parseImageFromUri()`.
4. `PaymentOcrParser.parseImage()` runs on-device OCR via ML Kit.
5. `ParsedPayment(senderName, amount)` is persisted to Room and displayed in the UI.
6. User taps "Create Receipt" → `ReceiptApiClient` calls iCount API.

### iCount Credentials

`ReceiptApiClient` requires `ICountCredentials(cid, user, pass)`.
Set `viewModel.iCountCredentials = ICountCredentials(...)` at app startup
(e.g., from `SharedPreferences` or a settings screen — to be added).

## Development Conventions

### Branch Strategy

- Feature branches: `claude/<descriptor>` or `feature/<descriptor>`.
- Always push with `git push -u origin <branch-name>`.

### Commit Messages

- Imperative mood: "Add listener endpoint" not "Added listener endpoint".

### Build & Run

```bash
# Requires Android Studio Hedgehog or newer / Android SDK 34
./gradlew assembleDebug
```

## Project Structure

```
autokabala-listener/
├── gradle/
│   ├── libs.versions.toml          # Version catalog (all dependency coordinates)
│   └── wrapper/gradle-wrapper.properties
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml     # SEND intent-filter for image sharing
│       ├── res/values/
│       │   ├── strings.xml
│       │   └── themes.xml
│       └── java/com/autokabala/listener/
│           ├── MainActivity.kt     # Handles shared image URI (onCreate + onNewIntent)
│           ├── MainViewModel.kt    # Orchestrates OCR → Room → iCount
│           ├── MainScreen.kt       # Compose UI
│           ├── PaymentOcrParser.kt # ML Kit OCR + Hebrew regex extraction
│           ├── ReceiptApiClient.kt # iCount API v3 (client lookup + doc creation)
│           ├── data/
│           │   ├── PaymentRecord.kt    # Room entity
│           │   ├── PaymentDao.kt       # DAO
│           │   └── PaymentDatabase.kt  # Singleton RoomDatabase
│           └── ui/theme/
│               └── Theme.kt        # MaterialTheme with dynamic colour
├── build.gradle.kts
├── settings.gradle.kts
└── CLAUDE.md
```

## Key Reminders for AI Assistants

1. **Read before writing.** Always read existing files before proposing changes.
2. **Minimal changes.** Only make changes that are directly requested or clearly necessary.
3. **No over-engineering.** Avoid adding features, abstractions, or "improvements" beyond what is asked.
4. **Security first.** Do not introduce command injection, XSS, SQL injection, or other OWASP Top 10 vulnerabilities.
5. **Do not invent ML Kit artifacts.** Only use documented, resolvable artifact coordinates.
6. **Update this file.** When significant project structure, tooling, or conventions change, update CLAUDE.md.
