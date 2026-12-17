# 16 — Development Setup (V2 Android)

> This guide describes the development environment used by the V2 Android
> project. Follow these steps on your machine if setting it up elsewhere.

## 1. Prerequisites

| Tool | Version |
|------|---------|
| Android Studio | Ladybug (2024.2.1) or newer |
| JDK | 17 (Studio bundled runtime is fine) |
| Android SDK | Platform 35 + Build-Tools |
| Gradle | 8.9 (AGP 8.7.3 requires 8.9+) |
| Device/emulator | Android 7.0 (API 24) or newer |

## 2. Project facts

| Setting | Value |
|---------|-------|
| Package / applicationId | `com.muhib68442.trackmint` |
| Debug applicationId | `com.muhib68442.trackmint.debug` |
| minSdk | 24 |
| targetSdk / compileSdk | 35 |
| UI | Jetpack Compose + Material 3 |
| Database | Room (SQLite), schema v1 |
| DI | Hilt (KSP) |
| Settings | Preferences DataStore |

## 3. First open

1. Open the project root (`G:\Trackmint v2.0.1`) in Android Studio.
2. Let Studio use its bundled JDK 17:
   **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
3. If Studio reports a missing Gradle wrapper JAR, generate it once.
   In a terminal with Gradle 8.9 installed:

   ```bash
   cd "G:\Trackmint v2.0.1"
   gradle wrapper --gradle-version 8.9
   ```

   Then reload the project. (`gradle-wrapper.properties` is already present.)
4. Install SDK Platform 35 via **SDK Manager** if prompted.
5. Sync. The first sync downloads dependencies from Google/Maven Central.

## 4. Commands (after sync)

```bash
# Debug APK
gradlew.bat assembleDebug

# Install on a connected device
gradlew.bat installDebug

# Unit tests
gradlew.bat testDebugUnitTest

# Instrumented tests (device/emulator)
gradlew.bat connectedDebugAndroidTest

# Release build (requires signing config — see 10-BUILD-AND-RELEASE.md)
gradlew.bat assembleRelease
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

## 5. What is already implemented

- Gradle setup, version catalog, manifest, icons, Poppins font.
- Material 3 theme (mint light/dark, dynamic color toggle, font scaling).
- Navigation shell: Dashboard, Records, Statistics, Settings, record detail,
  About, Import/Export (placeholder).
- Room schema: records, entries, categories, app_meta + DAOs + migrations policy.
- Repositories for records, entries and settings (DataStore).
- Working Dashboard, Records CRUD, record detail with entry
  add/edit/delete, Settings (currency, theme, font size), About.
- Statistics and Import/Export are placeholders for the next milestones.

## 6. What is intentionally not done

- No release keystore, no signing config, no Play Store upload.
- Statistics charts, search/sort, import/export, onboarding not implemented yet.
- `app/schemas/` is generated on the first successful Room/KSP build; commit it.

## 7. Troubleshooting

| Symptom | Fix |
|---------|-----|
| `Unsupported class file major version` | Set Gradle JDK to 17 (not 21+ if AGP complains) |
| `SDK location not found` | Create `local.properties` with `sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk` |
| Wrapper JAR missing | Run `gradle wrapper --gradle-version 8.9` |
| KSP/Hilt errors after version bump | Keep Kotlin, KSP and Hilt versions aligned as in `gradle/libs.versions.toml` |
| Icons look like a plain green square | Replace icons with Android Studio's **Image Asset** tool later |
