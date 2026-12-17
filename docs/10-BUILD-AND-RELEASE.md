# 10 — Build and Release Setup

This document describes the current V2 Android build and release setup.

## 1. Project identity

| Setting | Value |
|---------|-------|
| Namespace / applicationId | `com.muhib68442.trackmint` |
| Debug applicationId | `com.muhib68442.trackmint.debug` |
| Display name | `TrackMint` |
| Min SDK | 24 |
| Target / compile SDK | 35 |
| Version code | 2 |
| Version name | `2.0.0` |
| Compose | Enabled |
| BuildConfig | Enabled |

## 2. Build commands

Set up the Android SDK environment, then run from the repository root:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Release build with R8 and resource shrinking enabled:

```powershell
.\gradlew.bat :app:assembleRelease
```

Outputs:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk` when release signing is configured
- `app/build/outputs/apk/release/app-release-unsigned.apk` when release signing is not configured

R8 mapping files are written to:

- `app/build/outputs/mapping/release/`

## 3. Release signing

Release signing is configured in `app/build.gradle.kts`, but is only enabled
when signing values are available. Values can be provided either through
`keystore.properties` in the repository root or through environment variables.

`keystore.properties` is git-ignored. Do not commit it.

Copy `keystore.properties.example` to `keystore.properties`, then fill it:

```properties
storeFile=release.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=trackmint
keyPassword=YOUR_KEY_PASSWORD
```

`storeFile` may be absolute or relative to the repository root.

Environment variable equivalents:

```powershell
TRACKMINT_STORE_FILE
TRACKMINT_STORE_PASSWORD
TRACKMINT_KEY_ALIAS
TRACKMINT_KEY_PASSWORD
```

If all four values are present, `assembleRelease` produces a signed APK. If
they are missing, the release APK is unsigned and must not be distributed.

Do not use the debug keystore for distribution.

## 4. Git-ignored signing files

`.gitignore` includes:

```gitignore
*.jks
*.keystore
keystore.properties
secrets.properties
```

Keep a secure backup of the final release keystore and passwords outside the
repository.

## 5. Manifest essentials

The app has no `INTERNET` permission. File export/import uses the Storage
Access Framework.

Launcher activity:

```xml
<activity
    android:name=".MainActivity"
    android:exported="true"
    android:windowSoftInputMode="adjustResize"
    android:theme="@style/Theme.TrackMint">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

Automatic cloud backup and device transfer are disabled. The app uses explicit
JSON backup plus CSV export instead:

```xml
android:allowBackup="false"
android:fullBackupContent="false"
android:dataExtractionRules="@xml/data_extraction_rules"
```

## 6. R8 / ProGuard

Release builds use:

```kotlin
isMinifyEnabled = true
isShrinkResources = true
```

`app/proguard-rules.pro` keeps:

- Room database and annotated entity/DAO classes.
- kotlinx.serialization backup models and serializer companions.
- Hilt/Dagger generated classes.
- `Application` subclasses.

Always check `app/build/outputs/mapping/release/` after a release build.

## 7. Versioning

- `versionName`: user-facing semantic version.
- `versionCode`: monotonically increasing integer.
- Bump both before a release build.
- Tag releases on the `V2` branch only after release verification.

## 8. Quick-add shortcut

The **New record** launcher shortcut is registered dynamically on Android 7.1
(API 25) and newer through `ShortcutManager`. It opens `MainActivity` with
`com.muhib68442.trackmint.action.NEW_RECORD`, navigates to Records, and opens
the new record sheet.

No manifest shortcut resource is used.

## 9. Release checklist

- [ ] Version code and name bumped.
- [ ] Debug build and unit tests pass.
- [ ] Release build passes with R8 and resource shrinking.
- [ ] Release APK signed with the real release key.
- [ ] Launcher/adaptive/monochrome icons verified.
- [ ] Light/dark/large-font passes verified.
- [ ] Export JSON → clear → restore verified.
- [ ] CSV export verified.
- [ ] Records, entries, totals, filters, sort, search, and undo verified.
- [ ] Categories sort/reorder verified.
- [ ] Quick-add launcher shortcut verified.
- [ ] Tap sounds verified as fixed-on.
- [ ] No `INTERNET` permission.
- [ ] Keystore backed up outside the repository.
