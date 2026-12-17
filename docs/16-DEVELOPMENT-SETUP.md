# 16 — Development Setup (V2 Android)

This guide describes the local setup used for the shipped V2 Android project.

## 1. Prerequisites

| Tool | Version |
|------|---------|
| Android Studio | Ladybug (2024.2.1) or newer |
| JDK | 17 (Studio bundled runtime is fine) |
| Android SDK | Platform 35 + Build-Tools |
| Gradle | 8.9 via the committed wrapper |
| Device/emulator | Android 7.0 (API 24) or newer |

## 2. Project facts

| Setting | Value |
|---------|-------|
| Package / applicationId | `com.muhib68442.trackmint` |
| Debug applicationId | `com.muhib68442.trackmint.debug` |
| minSdk | 24 |
| targetSdk / compileSdk | 35 |
| Version | `2.0.0` (`versionCode = 2`) |
| UI | Jetpack Compose + Material 3, Compose BOM 2024.12.01 |
| Database | Room 2.6.1 over SQLite, schema v2 |
| DI | Hilt 2.52 with KSP |
| Settings | Preferences DataStore 1.1.1 |
| Charts | Custom Compose `Canvas`; no chart library |
| Navigation | Navigation Compose 2.8.5, string routes |
| Unit tests | 91 JUnit 4 tests |
| Instrumented tests | None |

## 3. First open

1. Open the project root (`G:\Trackmint v2.0.1`) in Android Studio.
2. Use JDK 17:
   **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
3. The Gradle wrapper is committed (`gradle-wrapper.jar` and
   `gradle-wrapper.properties` target Gradle 8.9). Regenerate it only if the
   JAR is actually missing.
4. Install SDK Platform 35 via **SDK Manager** if prompted.
5. Sync. The first sync downloads dependencies from Google/Maven Central.

Create `local.properties` locally if Studio cannot find the SDK:

```properties
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
```

`local.properties` is git-ignored.

## 4. Commands

From the repository root on Windows:

```powershell
# Debug APK
.\gradlew.bat :app:assembleDebug

# Install on a connected device
.\gradlew.bat :app:installDebug

# Unit tests
.\gradlew.bat :app:testDebugUnitTest

# Debug build + tests together
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest

# Release build (see signing notes below)
.\gradlew.bat :app:assembleRelease

# Android lint
.\gradlew.bat :app:lint
```

There are no `app/src/androidTest` sources, so `connectedDebugAndroidTest`
would not add coverage today.

Debug output: `app/build/outputs/apk/debug/app-debug.apk`.

## 5. Signing locally

Release signing is wired in `app/build.gradle.kts` and reads either
`keystore.properties` or `TRACKMINT_*` environment variables. See
[10-BUILD-AND-RELEASE.md](./10-BUILD-AND-RELEASE.md#3-release-signing).

A real `release.keystore` and local `keystore.properties` exist in this
workspace. Both are git-ignored; real passwords are not printed or committed.
Keep a secure copy outside the repository.

## 6. What is implemented

- Gradle setup, version catalog, manifest, adaptive launcher icons, Poppins
  font, vector logo, and dynamic quick-add shortcut.
- Material 3 mint light/dark themes, dynamic-color opt-in, zero-elevation
  shapes, and font scaling.
- String-route navigation with Dashboard, Records, Statistics, Settings,
  record detail, Categories, Backup & data, and About.
- Room schema v2 with records, entries, categories, `app_meta`, DAOs, and
  `MIGRATION_1_2`; schemas `1.json` and `2.json` are committed.
- Repositories for records, entries, categories, statistics, settings, backup,
  and in-memory Undo.
- Full records/entries flow: search, filters, sort, undo, calculator, invoice
  share/copy, dates, notes, and category picker.
- Statistics with preset ranges, monthly bars, and category donut.
- JSON v2 backup/restore (merge/replace), CSV export, clear all data.
- 91 JUnit unit tests under `app/src/test/java/.../core/**`.

## 7. What is intentionally not done

- v1 backup import.
- Onboarding / first-run flow.
- Adaptive navigation rail/drawer or tablet list-detail layouts.
- Accent-color picker, high-contrast theme.
- Custom statistics range, balance-over-time line, top-expenses list.
- CSV import, encrypted backups, per-range CSV export.
- Widgets, budgets, recurring entries, notifications.
- App lock, biometrics, cloud sync, multi-user support.
- Instrumented Compose UI tests and Room migration tests.

## 8. Troubleshooting

| Symptom | Fix |
|---------|-----|
| `Unsupported class file major version` | Set Gradle JDK to 17 |
| `SDK location not found` | Create `local.properties` with the correct `sdk.dir` |
| Wrapper JAR missing | Regenerate with `gradle wrapper --gradle-version 8.9` only if absent |
| KSP/Hilt errors after a version bump | Keep Kotlin, KSP, and Hilt versions aligned in `gradle/libs.versions.toml` |
| Room schema/identity error after entity changes | Add a migration and commit the new schema JSON under `app/schemas/` |
| Launcher shows an old icon | Reinstall the app and check the launcher cache; adaptive icons are implemented |
| Release APK is unsigned | Provide all four `keystore.properties` values or the `TRACKMINT_*` env vars |

## 9. Verification and QC

- Automated: debug build, 91 JUnit tests, R8 release build, manifest/certificate
  checks have passed in the workspace.
- Manual: the user installs the signed APK and follows
  [12-TESTING.md](./12-TESTING.md#5-manual-qa-checklist).
- Git: commits and pushes are made only when explicitly requested. The V2 branch
  is currently ahead of `origin/V2`.
