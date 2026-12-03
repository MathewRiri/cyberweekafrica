# Project overview

## Inspection snapshot

This document describes the repository as inspected on 3 December 2026. The checked-out branch is `develop`, tracking `origin/develop`; its remote is the public repository `MathewRiri/cyberweekafrica`. The worktree was clean before this documentation was added.

## Project structure

```text
.
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/cyberweekcompanion/app/
│       │   │   ├── MainActivity.kt
│       │   │   └── ui/theme/{Color.kt,Theme.kt,Type.kt}
│       │   ├── keepRules/rules.keep
│       │   └── res/
│       │       ├── drawable/                 # launcher icon vectors
│       │       ├── mipmap-*/                  # launcher icon raster variants
│       │       ├── values/{colors,strings,themes}.xml
│       │       └── xml/{backup_rules,data_extraction_rules}.xml
│       ├── test/java/.../ExampleUnitTest.kt
│       └── androidTest/java/.../ExampleInstrumentedTest.kt
├── gradle/
│   ├── libs.versions.toml
│   ├── gradle-daemon-jvm.properties
│   └── wrapper/{gradle-wrapper.jar,gradle-wrapper.properties}
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

The sole application module uses namespace and application ID `com.cyberweekcompanion.app`. Kotlin sources currently live directly under this package and its `ui.theme` child package. No feature, data, domain, navigation, or resource-specific Kotlin packages are present.

## Build and platform configuration

- Android Gradle Plugin: **9.5.3** (`gradle/libs.versions.toml`).
- Kotlin: **2.2.10**, through `org.jetbrains.kotlin.plugin.compose`; no separate Kotlin Android plugin is declared.
- Gradle wrapper: **9.6.0**.
- Gradle daemon JDK toolchain: **25**. Java source and bytecode compatibility are **11**.
- `compileSdk`: **37**; `targetSdk`: **37**; `minSdk`: **24**.
- `versionCode`: **1**; `versionName`: **1.0**.
- Compose is enabled in `app/build.gradle.kts`, with Compose compiler plugin and Compose BOM **2026.02.01**.
- Material 3 is supplied by `androidx.compose.material3:material3` through the Compose BOM.
- The module has a `release` build type with optimization enabled and package-scope keep patterns for AndroidX, Kotlin and kotlinx packages.
- Dependency repositories are Google and Maven Central, centrally configured in `settings.gradle.kts`.

## Dependencies

Runtime declarations: AndroidX Core KTX, Activity Compose, Lifecycle Runtime KTX, Compose UI, UI graphics, UI tooling preview, and Compose Material 3. Test declarations: JUnit 4, AndroidX JUnit, Espresso, Compose UI test JUnit 4, and the Compose UI test manifest. Debug declarations include Compose UI tooling and the test manifest.

No navigation, networking, persistence, dependency injection, image loading, or analytics library is declared. The two test classes are generated samples: one checks integer addition and one checks the application package name. They do not verify product behavior.

## Current app behavior

`MainActivity` is the sole launcher activity, marked exported with MAIN/LAUNCHER intent filter. It enables edge-to-edge rendering and displays a Material 3 `Scaffold` containing `Greeting("Android")`, which renders “Hello Android!”. The app has no other implemented screen or user workflow.

## UI system and assets

`CyberweekCompanionTheme` selects dynamic light/dark Material 3 colors on Android 12+ by default; elsewhere it uses the static starter palettes. `Color.kt` contains the standard purple/pink starter colors. `Type.kt` overrides only `bodyLarge` and uses the default font family. `res/values/colors.xml` contains a separate legacy purple/teal palette, while `themes.xml` selects the platform Material Light no-action-bar theme. The manifest label is “Cyberweek Companion”.

Assets are limited to generated Android launcher icon vectors and mipmap variants, plus standard backup/data extraction rules. No app-specific illustrations, fonts, photos, or other content assets were found.

## Documentation status

Before this inspection, there was no `docs/` directory or project-level README. The files in this directory record the current state and suggested next steps; suggestions are not implemented features.
