# Project overview

## Current snapshot

Updated on 3 December 2026. The active branch is `develop`, tracking the public repository `MathewRiri/cyberweekafrica`. This is a single-module Android app using Kotlin, Jetpack Compose, and Material 3.

## Project structure

```text
app/src/main/java/com/cyberweekcompanion/app/
├── MainActivity.kt
└── ui/
    ├── components/DesignComponents.kt
    ├── feature/home/HomeScreen.kt
    │   └── components/{HomeHeroCard,ProgrammePreview,QuickAccessGrid,AnnouncementsSection}.kt
    ├── navigation/AppNavigation.kt
    └── theme/{Color.kt,Theme.kt,Type.kt}
app/src/main/res/font/inter.ttf
docs/{DESIGN_RULES,DESIGN_SYSTEM,APP_ARCHITECTURE,DEVELOPMENT_LOG,DEVELOPMENT_ROADMAP}.md
```

The app namespace and application ID are `com.cyberweekcompanion.app`.

## Build configuration

- Android Gradle Plugin 9.5.3, Gradle wrapper 9.6.0.
- Kotlin 2.2.10 with the Kotlin Compose compiler plugin.
- Daemon JDK toolchain 25; Java source/target compatibility 11.
- `compileSdk` 37, `targetSdk` 37, `minSdk` 24.
- Compose and Material 3 use the existing BOM 2026.02.01.
- Versions and single-module configuration are unchanged. Phosphor icons are provided by `com.adamglin:phosphor-icon`.

## Application state

`MainActivity` is the launcher and hosts an edge-to-edge Compose shell. Home is a scrollable screen with an event identity hero, unpublished programme state, quick-access grid, FAQ assistant shortcut, and announcements empty state. No verified programme or announcements are included.

The floating icon-only navigation retains exactly five destinations: Home, Agenda, Assistant, Questions, and Social. Assistant has a slight raised treatment. Agenda and Assistant currently route to generic placeholders. Unimplemented quick-access and notification actions show snackbars. There is no navigation graph, back stack, backend, authentication, or persistence.

## Design foundation

The app follows the Quiet Almanac warm-paper design rules with near-black primary ink in light mode and warm light primary ink in dark mode. It uses Inter with tabular/lining numerals, Phosphor icons, 20 dp card corners, tonal surfaces, and system-default light/dark themes. Inter is bundled at `app/src/main/res/font/inter.ttf`; its SIL Open Font License is in `docs/INTER_FONT_LICENSE.txt`.

Reusable presentation components are in `ui/components/DesignComponents.kt`. Home-specific pieces are in `ui/feature/home/`. The launcher artwork is generated template art; no official CyberWeek Africa logo asset was present.

## Tests and dependencies

The project retains generated sample tests plus Home and bottom-navigation Compose instrumentation checks. Runtime dependencies include AndroidX Core KTX, Activity Compose, Lifecycle Runtime KTX, Compose UI, Material 3, Phosphor icons, and Compose tooling preview. There is no navigation, network, persistence, DI, or analytics library.
