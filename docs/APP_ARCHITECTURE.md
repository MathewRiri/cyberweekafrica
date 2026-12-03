# App architecture

## Current architecture

The application is presently a single-module Android app with a very small, activity-hosted Compose UI:

```text
AndroidManifest.xml
  └── MainActivity (launcher; edge-to-edge)
      └── CyberweekCompanionTheme
          └── Material 3 Scaffold
              └── Greeting("Android")
```

`MainActivity.kt` currently owns the entry point and the only screen composable (`Greeting`). The `ui.theme` package provides Material 3 color scheme selection and typography. There are no ViewModels, repositories, domain models, navigation graph, persistence layer, network clients, or feature packages.

## Existing component inventory

| Component | Location | Observed responsibility |
|---|---|---|
| `MainActivity` | `app/src/main/java/com/cyberweekcompanion/app/MainActivity.kt` | Launcher activity, edge-to-edge setup and Compose content host |
| `Greeting` | `MainActivity.kt` | Minimal placeholder text composable |
| `GreetingPreview` | `MainActivity.kt` | Compose preview for the placeholder |
| `CyberweekCompanionTheme` | `ui/theme/Theme.kt` | Dynamic or static Material 3 color scheme and typography provider |
| Palette values | `ui/theme/Color.kt` | Starter purple, purple-grey, and pink colors for light/dark palettes |
| `Typography` | `ui/theme/Type.kt` | Starter Material typography with `bodyLarge` customized |

## Proposed architecture for future work

Keep the current single app module until actual feature scope justifies more modules. As screens and behavior are defined, a practical Compose organization would be:

```text
com.cyberweekcompanion.app
├── MainActivity.kt                 # app host
├── navigation/                     # routes and navigation host, if needed
├── ui/
│   ├── theme/                       # existing theme system
│   ├── components/                  # shared UI components
│   └── feature_name/                # screen and feature-specific UI/state
├── data/                            # repositories and data sources, when required
└── domain/                          # only for meaningful business rules/use cases
```

This is a recommendation, not a description of files already present. Add a navigation dependency and navigation host only after the first real multi-screen flow is agreed. Add data/domain layers when a concrete source of data or nontrivial business logic exists. Avoid placeholder services and speculative backends.

## Build and dependency wiring

Plugin and library versions are centralized in `gradle/libs.versions.toml`. `settings.gradle.kts` owns repository configuration and includes only `:app`. The app module enables Compose, uses the Compose compiler plugin, and imports the Compose BOM. Existing UI uses Compose Material 3.

## Known architecture concerns

- App UI and entry-point code currently share one file/package; this is acceptable for the starter but will become harder to navigate as real features are added.
- `Greeting` is explicit starter content and should be replaced only when product requirements and approved content are available.
- XML colors and Compose theme palette are separate definitions; no evidence found that the XML palette is used by the Compose screen.
- The included tests are template checks and provide no coverage for meaningful user flows.
- Navigation, state ownership, persistence, data sources, and offline behavior are not established. Decide these based on validated requirements rather than assuming them.
