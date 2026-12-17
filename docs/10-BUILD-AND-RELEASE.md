# 10 — Build and Release Setup

This document describes the implemented V2 Android build and release setup.

## 1. Project identity

| Setting | Value |
|---------|-------|
| Namespace / applicationId | `com.muhib68442.trackmint` |
| Debug applicationId | `com.muhib68442.trackmint.debug` |
| Debug version suffix | `-debug` |
| Display name | `TrackMint` |
| Min SDK | 24 |
| Target / compile SDK | 35 |
| JVM target | 17 |
| Version code | 2 |
| Version name | `2.0.0` |
| Compose | Enabled |
| BuildConfig | Enabled |
| Core library desugaring | Enabled (for `java.time` on API 24+) |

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
- `app/build/outputs/apk/release/app-release-unsigned.apk` when signing values are absent

R8 mapping files are written to `app/build/outputs/mapping/release/`.

## 3. Release signing

Signing is configured in `app/build.gradle.kts` but enabled only when all four
values are available. Values come from `keystore.properties` in the repository
root, or from environment variables. The Gradle file strips a UTF-8 BOM before
reading `keystore.properties`.

`keystore.properties` is git-ignored. Do not commit it. A template exists at
`keystore.properties.example`:

```properties
storeFile=release.keystore
storePassword=CHANGE_ME
keyAlias=trackmint
keyPassword=CHANGE_ME
```

`storeFile` may be absolute or relative to the repository root.

Environment variable equivalents:

```powershell
TRACKMINT_STORE_FILE
TRACKMINT_STORE_PASSWORD
TRACKMINT_KEY_ALIAS
TRACKMINT_KEY_PASSWORD
```

If all four are present, `assembleRelease` produces a signed APK. If any are
missing, the release APK is unsigned and must not be distributed. Do not use the
debug keystore for distribution.

## 4. Git-ignored signing files

Current `.gitignore` includes:

```gitignore
*.iml
.gradle/
/local.properties
/.idea/
/build/
/captures/
.externalNativeBuild/
.cxx/
app/build/
app/release/
app/debug/

*.jks
*.keystore
keystore.properties
secrets.properties

*.log
.kotlin/
```

A real release key was generated locally for this project. It and
`keystore.properties` are ignored and are not part of the repository. Real
passwords are never printed or written to docs. Keep a secure backup of the
keystore and passwords outside the repository.

## 5. Manifest essentials

The app has no `INTERNET` permission. File export/import uses the Storage
Access Framework.

```xml
<application
    android:name=".TrackMintApp"
    android:allowBackup="false"
    android:fullBackupContent="false"
    android:dataExtractionRules="@xml/data_extraction_rules"
    android:icon="@mipmap/ic_launcher"
    android:roundIcon="@mipmap/ic_launcher_round"
    android:label="@string/app_name"
    android:supportsRtl="true"
    android:theme="@style/Theme.TrackMint">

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
</application>
```

`res/xml/data_extraction_rules.xml` excludes root, database, sharedpref, and
external domains from both cloud backup and device transfer. The app relies on
explicit JSON backup and CSV export instead.

## 6. R8 / ProGuard

Release builds use:

```kotlin
isMinifyEnabled = true
isShrinkResources = true
```

`app/proguard-rules.pro` keeps:

- Room generated subclasses and annotated entities/DAOs.
- kotlinx.serialization backup models, companion objects, and serializers.
- Hilt/Dagger and `javax.inject` generated classes.
- `Application` subclasses.

Always check `app/build/outputs/mapping/release/` after a release build.

## 7. Versioning

- `versionName`: user-facing semantic version.
- `versionCode`: monotonically increasing integer.
- Both are defined in `app/build.gradle.kts`.
- Bump both before a new release.
- Tag releases only after release verification and only when requested.

## 8. Quick-add shortcut

The **New record** launcher shortcut is registered dynamically on Android 7.1
(API 25)+ through `ShortcutManager`. It opens `MainActivity` with
`com.muhib68442.trackmint.action.NEW_RECORD`, navigates to Records, and opens
the new-record sheet. No manifest shortcut resource is used.

## 9. Current release verification state

Verified in the workspace on 2026-12-17:

- Debug build passes.
- 91 JUnit tests pass, 0 failures.
- R8/minify and resource shrink are enabled; mapping files exist.
- Signed release APK exists at `app/build/outputs/apk/release/app-release.apk`.
- Release certificate subject:
  `CN=TrackMint, OU=Mobile, O=TrackMint, L=Unknown, ST=Unknown, C=BD`.
- SHA-256 fingerprint:
  `727c7e4b85e12ea4ad6575ec2b2bf3dd232c453b7ea0144feffd0139182faaff`.
- Release manifest: `versionCode='2'`, `versionName='2.0.0'`,
  `sdkVersion:'24'`, `targetSdkVersion:'35'`, label `TrackMint`, no
  `INTERNET` permission.

Final on-device smoke testing is still pending and is performed by the user.
The branch is ahead of `origin/V2` and has not been pushed.

## 10. Release checklist

- [x] Version code and name bumped to `2` / `2.0.0`.
- [x] Debug build and 91 unit tests pass.
- [x] Release build passes with R8 and resource shrinking.
- [x] Release APK signed with the locally generated real release key.
- [x] Launcher/adaptive/monochrome icons implemented.
- [x] R8 mapping files present.
- [x] No `INTERNET` permission.
- [x] Keystore and passwords excluded from Git.
- [ ] Launcher/adaptive/monochrome icons verified on device.
- [ ] Light/dark/large-font passes verified on device.
- [ ] Export JSON → clear → restore verified on device.
- [ ] CSV export verified on device.
- [ ] Records, entries, totals, filters, sort, search, and undo verified.
- [ ] Categories sort/reorder verified.
- [ ] Quick-add launcher shortcut verified.
- [ ] Tap sounds verified as fixed-on.
- [ ] Keystore backed up outside the repository by the user.
- [ ] Push/tag performed only if explicitly requested.
