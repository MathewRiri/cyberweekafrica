# App architecture

## Current structure

The project remains a single Android app module with namespace and application ID `com.cyberweekcompanion.app`.

```text
app/src/main/java/com/cyberweekcompanion/app/
├── MainActivity.kt                    # launcher and app shell
└── ui/
    ├── components/DesignComponents.kt  # reusable presentation components
    ├── navigation/AppNavigation.kt    # five destinations and bottom bar
    └── theme/
        ├── Color.kt                   # palette, spacing, and corner tokens
        ├── Theme.kt                   # light/dark/system Material theme
        └── Type.kt                    # bundled Manrope and typography scale
```

## Application host and navigation

`MainActivity` remains the manifest launcher, enables edge-to-edge rendering, and hosts `CyberWeekAppFoundation` in Compose. The app shell uses a Material 3 `Scaffold` and a custom bottom bar. The bar contains exactly five destinations in order: Home, Agenda, Assistant, Questions, Social. The Assistant item has a raised circular treatment. Selection is held with saveable Compose state.

This is a navigation foundation, not a navigation graph: selecting an item changes the selected destination and a generic “being prepared” placeholder. There is no Navigation Compose dependency, deep link handling, back stack, or feature screen implementation. My Agenda is not a bottom navigation destination.

## UI components

`ui.components.DesignComponents.kt` contains reusable `PrimaryButton`, `SecondaryButton`, `IconButton`, `EventCard`, `SectionHeader`, `FilterChip`, `SearchField`, `EmptyState`, `LoadingState`, and `ErrorState` composables. They use Material theme colors and typography, shared shape/spacing values where applicable, and minimum touch sizing. `EventCard` accepts caller supplied content and data; the project includes no event records.

Official Compose Material icons are provided by `androidx.compose.material:material-icons-extended`, aligned by the existing Compose BOM.

## Theme and fonts

`CyberweekCompanionTheme` accepts `ThemeMode.SYSTEM`, `LIGHT`, or `DARK`; SYSTEM is the default. Explicit brand light and dark schemes prevent Android dynamic color from replacing the app palette. Semantic success, warning, and error colors are supplied through `LocalCyberWeekStatusColors`.

`Manrope` is loaded from the bundled variable font at `res/font/manrope.ttf` and registered with explicit weight variations from 200 through 800. `CyberWeekTypography` populates all Material 3 typography roles. The font's SIL Open Font License is stored in `docs/MANROPE_FONT_LICENSE.txt`.

## Data and feature boundaries

There are no feature packages, ViewModels, data repositories, backend clients, authentication flows, or persistence layer. No CyberWeek Africa event details are embedded in the UI. Add those boundaries only when a confirmed product flow and trusted source require them; keep the existing single module until there is a reason to split it.
