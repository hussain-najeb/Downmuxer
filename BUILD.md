Welcome to the build documentation of **Downmuxer**!

This document explains what you need to compile **Downmuxer** locally, how the Gradle build variants and ABI splits work, how to sign release APKs, and how to run the test suite.

## What you need

You only need two things to build the Android app itself:

1. **Java 17 or newer** (recommended: **JDK 17** or **JDK 21** from **Eclipse Temurin**) configured on your `PATH` / `JAVA_HOME`.
2. **Android SDK** with **Compile SDK 37** (`compileSdk = 37`) installed, and `sdk.dir` set in `local.properties` (or `ANDROID_HOME` / `ANDROID_SDK_ROOT` exported in your shell).

> [!NOTE]
> You do **not** need Docker, the Android NDK, or Termux to build **Downmuxer** itself — the native binaries (`yt-dlp`, `FFmpeg`, `QuickJS-NG`, `Aria2-Next`, `Python`, `Curl-Impersonate`) are pulled via Gradle from [**YoutubeDL-Android Next**](https://github.com/hussain-najeb/youtubedl-android-next) on JitPack. If you want to cross-compile those native binaries from source yourself, see its [build documentation](https://github.com/hussain-najeb/youtubedl-android-next/blob/master/build-scripts/BUILD.md).

## Quick Build Commands

```bash
# Build debug APKs and run all unit tests
./gradlew assembleDebug testDebugUnitTest

# Build R8-minified release-like APKs signed with the debug key (great for testing R8)
./gradlew assembleReleaseTest

# Build signed, R8-minified release APKs (requires keystore.properties)
./gradlew assembleRelease
```

> [!TIP]
> Avoid running bare `./gradlew build` on machines with limited RAM — it builds **all three** build types (`debug`, `release`, and `releaseTest`) across every ABI split in parallel (9 APKs + two R8 minification passes at once). Prefer targeting the specific variant you want (`assembleDebug`, `assembleReleaseTest`, or `assembleRelease`), and run `./gradlew --stop` first if Android Studio already has a busy Gradle daemon open.

## Build Variants

`app/build.gradle.kts` defines three build types:

| Build Type | Application ID | Version Suffix | R8 Minify & Shrink | Signing Key |
| :--- | :--- | :--- | :--- | :--- |
| `debug` | `org.foss.downmuxer.debug` | `-debug` | No | Debug keystore |
| `releaseTest` | `org.foss.downmuxer.test` | `-test` | Yes | Debug keystore |
| `release` | `org.foss.downmuxer` | *(none)* | Yes | `keystore.properties` (if present) |

Because `debug` and `releaseTest` use distinct `applicationIdSuffix` values (`.debug` and `.test`), you can keep them installed alongside the real `release` build on the same phone without overwriting your data.

## APK Splits & ABI Version Codes

Because the bundled native stack (`Python`, `FFmpeg`, `Aria2-Next`, `QuickJS-NG`) is architecture-specific, **Downmuxer** enables ABI splits by default so each APK stays around **31–34 MB** instead of shipping a massive universal APK.

Each ABI gets its own deterministic `versionCode` calculated as `baseVersionCode * 10 + abiCode`:

| ABI | `abiCode` | `versionCode` (at `base = 1`) | Output APK |
| :--- | ---: | ---: | :--- |
| `armeabi-v7a` | `1` | `11` | `app-armeabi-v7a-release.apk` |
| `arm64-v8a` | `2` | `12` | `app-arm64-v8a-release.apk` |
| `x86_64` | `3` | `13` | `app-x86_64-release.apk` |

If you want to build for a **single ABI** without Gradle's `splits` block (for example, in CI or an F-Droid recipe), pass `-PnoSplits` and `-PABI_FILTERS`:

```bash
./gradlew assembleRelease -PnoSplits -PABI_FILTERS=arm64-v8a
```

`dependenciesInfo` (`includeInApk` and `includeInBundle`) is disabled in `app/build.gradle.kts` so Google's encrypted dependency signing block is never injected into release APKs.

## Signing a Release Build

Release signing is configured automatically whenever a `keystore.properties` file exists in the repository root (`keystore.properties` and `*.jks` / `*.keystore` are gitignored).

#### 1. Generate a keystore (one-time)

```bash
mkdir -p ~/.keystores
keytool -genkeypair -v \
  -keystore ~/.keystores/downmuxer-release.jks \
  -storetype PKCS12 \
  -keyalg RSA -keysize 4096 \
  -validity 10000 \
  -alias downmuxer
```

#### 2. Create `keystore.properties` in the project root

```properties
storeFile=/home/your-user/.keystores/downmuxer-release.jks
storePassword=YOUR_PASSWORD
keyAlias=downmuxer
keyPassword=YOUR_PASSWORD
```

#### 3. Build and verify

```bash
./gradlew assembleRelease
keytool -printcert -jarfile app/build/outputs/apk/release/app-arm64-v8a-release.apk
```

> [!IMPORTANT]
> Never commit your `.jks` keystore or `keystore.properties`, and always keep an offline/encrypted backup of both the keystore file and its password. Losing the signing key prevents existing users from installing future updates without uninstalling the app first.

## Project Structure

All app source lives under `app/src/main/java/org/foss/downmuxer/`:

| Package | What it owns |
| :--- | :--- |
| `main/` | `MainActivity` (edge-to-edge, Share Sheet / deep-link intent capture, `YoutubeDL` init), `HomeScreen`, and `HomeCanvas` |
| `ytdlp/` | Single downloader (`Downloader`, `DownloadWorker`, `DownloaderViewModel`), Quick Downloads, Sequential queue (`SequentialViewModel`), format pickers, and History UI |
| `ffmpeg/` | On-device converter (`FFmpegWorker`, `FFprobe`, `FFmpegViewModel`), format choices, conversion cards, and log viewer |
| `settings/` | Preferences UI (Downloader, Converter, About, Library versions), `DownloaderSettingsViewModel`, `FFmpegSettingsViewModel`, and dynamic FFmpeg argument builder |
| `database/` | **Room** database (`AppDatabase`, `DownloadsDao`, `DownloadsDatabaseViewModel`) for local download history |
| `dataStore/` | **Preferences DataStore** persistence (`SettingDownloaderStorage`, `SettingFFmpegStorage`) |
| `components/` | Shared **Jetpack Compose** UI components (scaffolds, buttons, tiles, dialogs, format tiles, snackbar) |
| `utils/` | Type-safe `@Serializable` navigation (`AppNavigator`), `MediaStore` export (`CopyFileToDownloadFolder`), notification permissions (`Notifications`), media/URL openers |

## Testing

Unit tests use **JUnit 5 (Jupiter)** and **kotlinx-coroutines-test** and run entirely on the JVM (no device or emulator needed):

```bash
./gradlew testDebugUnitTest
```

Current test suites under `app/src/test/java/org/foss/downmuxer/`:

| Test Suite | What it covers |
| :--- | :--- |
| `YtdlpRequestBuilderTest.kt` | yt-dlp request argument generation (formats, qualities, aria2c, SponsorBlock, QuickJS, impersonation, network flags) |
| `DownloaderSettingsTest.kt` | Downloader DataStore settings persistence and snapshot backup/restore |
| `DynamicFFmpegArgsTest.kt` | Dynamic FFmpeg argument construction (video/audio/image profiles, CRF, resolution, hardware encoding, filters) |
| `FFmpegSettingsStorageTest.kt` | FFmpeg DataStore settings persistence |

If you encounter any build issues or regressions, please open an issue on [GitHub](https://github.com/hussain-najeb/Downmuxer/issues).
