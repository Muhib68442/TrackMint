# 10 — Build and Release Setup

> This document describes how to configure and build the Android app. The
> planning agent does **not** create a keystore, sign, or produce an APK/AAB.
> Those steps are performed by you in Android Studio.

## 1. Project setup

1. Install **Android Studio** (latest stable) with the Android SDK.
2. Create a new **Empty Activity (Jetpack Compose)** project.
   - Name: `TrackMint`
   - Package: `com.trackmint.app` (confirm in open decisions)
   - Language: Kotlin
   - Minimum SDK: 24
3. Replace generated sources with the structure in
   [02-ARCHITECTURE.md](./02-ARCHITECTURE.md).

## 2. Gradle configuration (reference)

### `settings.gradle.kts`
```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "TrackMint"
include(":app")
```

### `build.gradle.kts` (root)
```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
```

### `app/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.trackmint.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.trackmint.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "2.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }
```

## 3. Version catalog

Use `gradle/libs.versions.toml` for all dependency versions. Keep versions in
one place; see the illustrative catalog in
[02-ARCHITECTURE.md](./02-ARCHITECTURE.md#10-dependencies-expected).

## 4. Manifest essentials

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:name=".TrackMintApplication"
        android:label="@string/app_name"
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.TrackMint">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- **No `INTERNET` permission.**
- **No storage permissions** (SAF handles files).
- `allowBackup`: set `false` for privacy, or define `dataExtractionRules` if
  enabling. Recommend `false` plus explicit user export.

## 5. Signing (release)

1. In Android Studio: **Build → Generate Signed Bundle/APK**.
2. Create a keystore (`.jks`) **outside the repository**.
3. Store passwords in your password manager; never commit them.
4. Add to `~/.gradle/gradle.properties` or use environment variables:
   ```properties
   TRACKMINT_STORE_FILE=/absolute/path/trackmint-release.jks
   TRACKMINT_STORE_PASSWORD=***
   TRACKMINT_KEY_ALIAS=trackmint
   TRACKMINT_KEY_PASSWORD=***
   ```
5. Reference them in `app/build.gradle.kts` only when needed.
6. Add `*.jks`, `*.keystore`, `keystore.properties` to `.gitignore`.

> Do not use debug signing for distribution; it cannot be updated with a
> release key later.

## 6. Build commands (you run these)

```bash
# Debug APK (installable on your device)
./gradlew assembleDebug

# Release AAB (for Play Store)
./gradlew bundleRelease

# Release APK (direct install)
./gradlew assembleRelease

# Install debug on a connected device
./gradlew installDebug
```

On Windows use `gradlew.bat`.

Outputs:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`

## 7. Installing on a device

- Enable **Developer options → USB debugging**.
- Connect via USB and run `./gradlew installDebug`, or:
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- Alternatively, share the APK file and side-load it (allow "Install unknown
  apps" for the file manager).

## 8. ProGuard / R8

- Keep Room entities (Room generates code; usually no keeps needed).
- Keep `kotlinx.serialization` generated serializers:
  ```proguard
  -keepattributes *Annotation*, InnerClasses
  -keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
  -keep,includedescriptorclasses class com.trackmint.app.**$$serializer { *; }
  -keepclassmembers class com.trackmint.app.** { *** Companion; }
  ```
- Test release builds before distribution.

## 9. Versioning

- `versionName`: semantic (`2.0.0`, `2.0.1`, `2.1.0`).
- `versionCode`: monotonically increasing integer.
- Changelog lives in the app's About screen (`whatsNew`).
- Tag releases on the V2 branch (you do this, not the agent).

## 10. CI (optional)

- GitHub Actions can run `./gradlew test lint assembleDebug` on push.
- Signing secrets stay in CI secret storage, never in code.
- The agent cannot push or configure repository secrets.

## 11. Release checklist

- [ ] `versionCode` / `versionName` bumped.
- [ ] Changelog updated.
- [ ] Release build tested on API 24 and latest.
- [ ] Light/dark/large-font passes.
- [ ] Export → clear → import round-trip verified.
- [ ] No `INTERNET` permission.
- [ ] ProGuard build installs and runs.
- [ ] Signed with the release key.
- [ ] Backup of the keystore taken.

## 12. Recommended `.gitignore` additions

```gitignore
# Android
*.iml
.gradle/
/local.properties
/.idea/
.DS_Store
/build/
/captures/
.externalNativeBuild/
.cxx/
app/build/

# Signing / secrets
*.jks
*.keystore
keystore.properties

# Room
/app/schemas/   # optional: commit schemas for migration tests instead
```
