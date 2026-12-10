# RexomiTV

RexomiTV is an Android TV app for browsing TMDB movie and television metadata, using local profiles and watchlists, and playing video with Android Media3. The app is built with Kotlin, Jetpack Compose for TV, Retrofit/OkHttp, Coil, DataStore, and Media3 ExoPlayer.

## Current features

- TMDB-backed home rails, trending, popular and latest content, search, genres, movie and TV details, cast, recommendations, seasons, and episodes.
- Local profiles with profile-specific saved titles and viewing progress.
- TV-oriented D-pad focus and navigation, dark styling, loading/error/empty states, and retry actions.
- Native Media3 playback using the Samplelib 30-second MP4 as the reference test source.

Content availability and individual metadata fields depend on TMDB responses. Episode runtimes are omitted when TMDB does not provide them. The sample video is a playback test stream; the app does not include licensed streams for TMDB titles.

## Requirements

- Android Studio with Android SDK Platform 36 and platform-tools installed.
- JDK 21 (Android Studio's bundled JBR is suitable when it is version 21).
- A TMDB API credential for development.

## TMDB setup

1. Create a TMDB API credential through your TMDB account.
2. In the project root, create or edit the ignored `local.properties` file.
3. Add one of these properties (do not commit the credential):

```properties
TMDB_READ_ACCESS_TOKEN=your_v4_read_access_token
# Or use a v3 API key instead:
# TMDB_API_KEY=your_v3_api_key
```

4. Sync Gradle and rebuild the app.

The credential is inserted into the app's BuildConfig at build time. This keeps it out of source control, but it does **not** protect it in a distributed APK. A production release should call TMDB through a server-side proxy and keep the credential on that server. End users do not enter a key when installing a build configured by its developer.

## Build and install

From PowerShell at the repository root:

```powershell
& (Join-Path $PWD 'gradlew.bat') :app:assembleDebug
```

Connect an Android TV emulator or device with USB debugging/ADB enabled, then install and launch:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
& $adb install -r .\app\build\outputs\apk\debug\app-debug.apk
& $adb shell monkey -p com.rexomi.tv 1
```

If the SDK is installed elsewhere, use that SDK's `platform-tools\adb.exe` path or configure `ANDROID_HOME` in the shell.

## Project structure

- `app/src/main/java/com/rexomi/tv/data`: TMDB API, models, repositories, and local profile storage.
- `app/src/main/java/com/rexomi/tv/domain`: repository contracts.
- `app/src/main/java/com/rexomi/tv/presentation`: Compose TV screens and the shared ViewModel.
- `app/src/main/java/com/rexomi/tv/core`: app entry, navigation, profile utilities, and theme.
- `gradle/libs.versions.toml`: dependency versions.
- `figma-UI.png`: supplied design reference; it is not an application screenshot.

## Verification and limitations

Build and emulator checks are performed from the current development checkout; device coverage depends on the connected emulator/device. The sample MP4 can demonstrate native playback controls, but cannot verify licensed movie playback, alternate audio tracks, or subtitle tracks for TMDB titles. Those features require media sources that provide the corresponding streams/tracks. The TMDB credential in a client app is extractable; use a backend proxy before public distribution.

This repository currently contains source and build configuration. It is not yet documented as a public GitHub release, and no captured application screenshots are included.

