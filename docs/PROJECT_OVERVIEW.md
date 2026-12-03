# Project overview

## Current snapshot

Inspected and updated on 3 December 2026. The working branch is `develop`, tracking `origin/develop`, for the public repository `MathewRiri/cyberweekafrica`. The project is a single-module Android application using Kotlin and Jetpack Compose.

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
│       │   │   └── ui/
│       │   │       ├── components/DesignComponents.kt
│       │   │       ├── navigation/AppNavigation.kt
│       │   │       └── theme/{Color.kt,Theme.kt,Type.kt}
│       │   └── res/
│       │       ├── font/manrope.ttf
│       │       ├── drawable/                 # launcher icon vectors
│       │       ├── mipmap-*/                  # launcher icon variants
│       │       ├── values/{colors,strings,themes}.xml
│       │       └── xml/{backup_rules,data_extraction_rules}.xml
│       ├── test/java/.../ExampleUnitTest.kt
│       └── androidTest/java/.../ExampleInstrumentedTest.kt
├── docs/                                      # project/design docs and font license
├── gradle/                                    # version catalog and wrapper settings
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

The app namespace and application ID remain `com.cyberweekcompanion.app`.

## Build configuration

- Android Gradle Plugin **9.5.3**, Gradle wrapper **9.6.0**.
- Kotlin **2.2.10**, with the Kotlin Compose compiler plugin.
- Daemon JDK toolchain **25**; Java source/target compatibility **11**.
- `compileSdk` **37**, `targetSdk` **37**, `minSdk` **24**.
- Jetpack Compose and Material 3 use the existing Compose BOM **2026.02.01**.
- Release optimization remains enabled as previously configured.

Task 02 retained these versions and the existing single-module configuration. It added `androidx.compose.material:material-icons-extended`, aligned through the Compose BOM, for official Material icons.

## Application state

`MainActivity` is the launcher and hosts an edge-to-edge Compose app shell. Home is implemented as a scrollable screen with an event identity hero, programme unpublished state, quick-access grid, FAQ assistant shortcut, and announcements empty state. No verified event programme or announcements are present. The shell has a custom five-item bottom navigation bar: Home, Agenda, Assistant, Questions, Social. The Assistant control is raised. Agenda actions select the existing Agenda placeholder; Assistant actions select its placeholder. Unimplemented quick-access and notification actions show a snackbar. There is no navigation graph, back stack, deep links, backend, authentication, or persistence.

Reusable components are in `ui/components/DesignComponents.kt`: primary/secondary buttons, icon button, event card, section header, filter chip, search field, and empty/loading/error states. Home UI is in `ui/feature/home/HomeScreen.kt`. The event card is a data-driven presentation component; no event entries are included.

## Design foundation and assets

The theme provides explicit light and dark lavender/purple Material 3 schemes, with system theme as the default and explicit LIGHT/DARK options available through `ThemeMode`. Manrope is bundled as a variable font at `app/src/main/res/font/manrope.ttf`, with its license in `docs/MANROPE_FONT_LICENSE.txt`. Typography covers every Material 3 text role. The project retains its generated Android launcher icon vectors and mipmap variants. No `design.md` or additional reference assets were present during inspection.

Some original template XML color resources remain in `res/values/colors.xml`; Compose screens use the Kotlin theme tokens instead.

## Tests and dependencies

Existing test files remain generated samples (integer arithmetic and application package name). No product behavior tests exist yet. Runtime dependencies include AndroidX Core KTX, Activity Compose, Lifecycle Runtime KTX, Compose UI, Material 3, Material extended icons, and Compose tooling preview. There is no navigation, network, persistence, DI, or analytics library.

## Documentation

- `APP_ARCHITECTURE.md` describes implemented structure and boundaries.
- `DESIGN_SYSTEM.md` records tokens, typography, components, and theme behavior.
- `DEVELOPMENT_LOG.md` records the Task 02 implementation and verification.
- `DEVELOPMENT_ROADMAP.md` remains an inspection-era roadmap and should be revisited as product scope is confirmed.
