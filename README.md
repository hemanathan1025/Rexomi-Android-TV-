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
