<<<<<<< HEAD
# RexomiTV

RexomiTV is a landscape Android TV application for discovering movies and television shows through TMDB, organizing local profiles and watchlists, and playing reference video with Android Media3. The experience is designed for a TV remote and D-pad, with dark styling and a focus-driven side navigation rail.

> **Project status:** the app has working source implementations for its main browsing, profile, discovery, and playback flows. for what was checked, what remains unverified, and the next steps. No claim of a physical-device test is made.

## Screenshots

These are captures of the running Android TV emulator, not the Figma reference:

![RexomiTV Home screen](docs/screenshots/home.png)

The emulator showed live TMDB titles and artwork during capture. Open the other verified screens:

- [Profile selection](docs/screenshots/profile-selection.png)
- [Movies](docs/screenshots/movies.png)
- [Shows](docs/screenshots/shows.png)
- [Search](docs/screenshots/search.png)
- [My List](docs/screenshots/my-list.png)
- [Movie details](docs/screenshots/movie-details.png)
- [TV details with season episodes](docs/screenshots/tv-details.png)
- [Native player with the Samplelib video](docs/screenshots/player.png)
- [D-pad focus on the side navigation](docs/screenshots/side-navigation.png)

`figma-UI.png` is a design reference, not a screenshot of the running app.

## Features

- Home with a featured title, Continue Watching, Top Rated, Trending, Latest Movies, Popular Movies and TV, upcoming movies, genres, recommendations, and profile-specific My List sections.
- Separate Movies, Shows, Search, and My List destinations in the TV side navigation.
- TMDB-backed trending, popular, latest, upcoming, top-rated, on-the-air, airing-today, genre, search, details, cast, recommendations, seasons, and episode data.
- Movie and TV detail screens with metadata, artwork, cast, recommendations, and Play / My List actions.
- Local profiles with profile-specific watchlists and playback progress stored on device. Profiles do not require an account.
- Native Media3 / ExoPlayer playback of `https://samplelib.com/mp4/sample-30s.mp4` as the reference stream, with transport controls, seeking, resume progress, and audio/subtitle track menus where the media provides tracks.
- TV-focused D-pad navigation, focus states, loading, empty, retry, and error UI; dark theme throughout.

TMDB provides metadata and artwork. It does not provide licensed playback streams for the titles returned by the API. The Samplelib MP4 is a test stream and is not associated with a movie or show in TMDB.

## Technology

- Kotlin and Jetpack Compose for TV
- AndroidX Navigation Compose and Lifecycle
- Retrofit, OkHttp, and Gson for TMDB requests
- Coil for TMDB images
- Preferences DataStore for local profiles, watchlists, and viewing progress
- AndroidX Media3 ExoPlayer and PlayerView for native playback
- Gradle Kotlin DSL; Android SDK Platform 36; Java/Kotlin bytecode target 17

## Requirements

- Android Studio with Android SDK Platform 36 and Android SDK Platform-Tools
- JDK 21 (Android Studio's bundled JBR is suitable if it is version 21)
- A TMDB API credential for development builds
- An Android TV emulator or Android TV device for the intended remote experience

The application declares Android API 23 as its minimum SDK and API 35 as its target SDK.

## Configure TMDB

1. Create a TMDB API credential through your TMDB account.
2. In the project root, create or edit `local.properties`. This file is ignored by Git.
3. Add either a v4 read access token or a v3 API key:

```properties
TMDB_READ_ACCESS_TOKEN=your_v4_read_access_token
# Or use a v3 API key:
# TMDB_API_KEY=your_v3_api_key
```

4. Sync Gradle, then build and run the app.

The Gradle configuration injects the credential into `BuildConfig` at build time. It is not checked into source control, so a developer-configured build does not ask the end user to enter a key. **A credential packaged in a client APK can still be extracted.** For public distribution, route requests through a backend and keep the credential server-side. Never commit `local.properties`, API keys, or access tokens.

## Build and install

From PowerShell at the repository root:

```powershell
& .\gradlew.bat :app:assembleDebug
```

Connect an emulator or device with ADB enabled and install the debug APK:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
& $adb install -r .\app\build\outputs\apk\debug\app-debug.apk
& $adb shell monkey -p com.rexomi.tv 1
```

If Android SDK is installed elsewhere, replace the ADB path with the SDK's `platform-tools\adb.exe`. In Android Studio, open this project, let Gradle sync, select an Android TV emulator, and run the `app` configuration.

## Use with a TV remote

- Move focus with the D-pad; press OK / Enter to activate focused content.
- Use Left from content to reach the side navigation rail. On the rail, Up/Down selects a destination; OK opens it.
- Use Back to return to the previous destination or close player overlays.
- Movie and show cards open their respective details. Play starts the reference stream; My List saves the item for the active local profile.
- Use the profile controls to switch or manage local profiles.

Individual focus paths and restoration behavior are still being rechecked; see the status report before treating every route as fully verified.

## Project layout

```text
app/src/main/java/com/rexomi/tv/
  core/            App navigation, profile persistence, and theme
  data/            TMDB API, DTOs, repository, and content models
  domain/          Repository contracts
  presentation/    TV screens and shared ViewModel
  components/      Cards, controls, layouts, and profile avatars
docs/
  screenshots/       Captures from the running app
```

## Known limits and verification

- The reference MP4 is not a licensed stream for TMDB titles. Actual playback availability for catalog movies and shows is outside this app's current data sources.
- Audio and subtitle menus can only select tracks that exist in the loaded media. The Samplelib reference may not include alternate audio or subtitle tracks.
- The emulator playback, main destination screens, profile chooser at cold start, and selected detail routes were verified. Fullscreen, seeking, all D-pad/focus paths, profile isolation, and every error classification still need additional checks.
- No physical Android TV device was available for this verification.
- The TMDB credential is extractable from a distributed APK; a server-side proxy is required before a public production release.
- The public repository URL is configured as the Git remote, but public accessibility and the final assessment handoff are not verified by this documentation update.

## TMDB attribution

This product uses the TMDB API but is not endorsed or certified by TMDB. See [TMDB's terms](https://www.themoviedb.org/terms-of-use) and [API documentation](https://developer.themoviedb.org/docs).
=======
# RexomiTV

RexomiTV is a Kotlin Android TV streaming-app foundation. Its interface is built with Jetpack Compose and AndroidX TV Material 3. This repository is the starting skeleton for a three-developer project, not a finished streaming service or a reproduction of the Figma designs.

## What is in place

- Android application ID: `com.rexomi.tv`
- Gradle Kotlin DSL build scripts, a version catalog, and the Gradle 8.14 wrapper
- Compose for TV, a shared dark theme and centralized brand colors
- Navigation routes and a navigation host for all 19 requested screens
- Nineteen simple screen placeholders, ready for feature development
- Starter component files and folders for the data, domain, and utility layers
- Android TV manifest declarations and launcher entry point

The configured dependencies include Retrofit, OkHttp, Coil, Room, DataStore, Media3 ExoPlayer, Kotlin Coroutines, and lifecycle Compose libraries. They are available to features, but API services, database tables, preferences, playback behavior, and ViewModels have **not** been implemented yet.

## Project map

```text
app/src/main/
├── AndroidManifest.xml
└── java/com/rexomi/tv/
    ├── MainActivity.kt
    ├── RexomiTVApp.kt
    ├── core/
    │   ├── common/                 Shared screen placeholder
    │   ├── constants/              App-wide constants
    │   ├── navigation/             ScreenRoutes and AppNavigation
    │   └── theme/                  Color, Theme, and Type
    ├── components/
    │   ├── cards/                  Movie and TV show card stubs
    │   ├── controls/               Button, navigation, focus, progress stubs
    │   ├── dialogs/                Dialog stub
    │   └── layout/                 Carousel stub
    ├── data/
    │   ├── local/                  Room data sources
    │   ├── model/                  Data and persistence models
    │   ├── remote/                 Retrofit services
    │   └── repository/             Repository implementations
    ├── domain/repository/           Repository contracts
    ├── presentation/                One package per screen
    └── utils/                       Shared utility functions
```

`gradle/libs.versions.toml` is the central dependency/version catalog. `app/build.gradle.kts` applies Android and Kotlin plugins, configures the app, and declares which dependencies it uses.

See [RUNNING.md](RUNNING.md) for installing prerequisites, building, and installing the app. See [KT_SESSION.md](KT_SESSION.md) for a beginner-friendly team walkthrough of Kotlin, Compose, the project files, and the architecture.

## Build readiness

JDK 21 and Gradle wrapper version 8.14 were verified in the setup environment. Gradle dependency resolution succeeded there; an Android SDK was not installed, so a complete Android build has not yet been verified. See [RUNNING.md](RUNNING.md) for the required SDK setup and build commands.
>>>>>>> origin/master
