# App architecture

## Current structure

The project remains a single Android app module with namespace and application ID `com.cyberweekcompanion.app`.

```text
app/src/main/java/com/cyberweekcompanion/app/
|-- MainActivity.kt                         # Launcher, edge-to-edge setup, and app shell
`-- ui/
    |-- feature/home/HomeScreen.kt          # Scrollable Home composition
    |   `-- components/
    |       |-- HomeHeroCard.kt
    |       |-- ProgrammePreview.kt
    |       |-- PartnersPreview.kt
    |       |-- QuickAccessGrid.kt           # Editorial list of interactive rows
    |       `-- AnnouncementsSection.kt
    |-- components/DesignComponents.kt      # Shared presentation components
    |-- navigation/AppNavigation.kt         # Five destinations and raised Assistant
    `-- theme/
        |-- Color.kt                        # Palette, spacing, and corner tokens
        |-- Theme.kt                        # Light, dark, and system Material themes
        `-- Type.kt                         # Bundled Inter and typography scale
```

## Application host and navigation

`MainActivity` remains the manifest launcher, sets transparent edge-to-edge system bars that follow system appearance, and hosts `CyberWeekAppFoundation` in Compose. Home is the initial destination. Other unimplemented destinations use the generic section placeholder.

The app shell uses a Material 3 `Scaffold` and a floating, icon-only Phosphor navigation pill. It contains exactly five destinations in order: Home, Agenda, Assistant, Questions, and Social. Assistant has a raised cream circular treatment. Selection is held with saveable Compose state.

This is a navigation foundation, not a navigation graph: selecting an item changes the selected destination. Agenda, Assistant, Questions, and Social feature screens are not implemented. Home routes programme and My Agenda actions to Agenda. The raised Assistant control selects Assistant. Notifications and unfinished quick-access destinations display an unavailable snackbar. There is no Navigation Compose dependency, deep link handling, or back stack. My Agenda is not a bottom navigation destination.

## Home screen

The Home screen is a scrollable composition with a typographic brand header, generic welcome, forest-green event identity hero, unpublished programme row, unpublished Partners & Sponsors preview, four interactive quick-access rows, and announcements empty state. The Assistant entry point is the raised bottom-navigation control. No official logo, speaker photo, session, date, venue, partner, or announcement data is bundled.

## UI components

`ui.components.DesignComponents.kt` contains reusable `PrimaryButton`, `SecondaryButton`, `IconButton`, `EventCard`, `SectionHeader`, `FilterChip`, `SearchField`, `EmptyState`, `LoadingState`, and `ErrorState` composables. They use Material theme colors and typography, shared shape and spacing values where applicable, and minimum touch sizing. `EventCard` accepts caller-supplied content and data; the project includes no event records.

Phosphor icons for Compose are provided by `com.adamglin:phosphor-icon`.

## Theme and fonts

`CyberweekCompanionTheme` accepts `ThemeMode.SYSTEM`, `LIGHT`, or `DARK`; SYSTEM is the default. Explicit warm-paper/forest light and dark schemes prevent Android dynamic color from replacing the app palette. Semantic status colors are supplied through `LocalCyberWeekStatusColors`.

`Inter` is loaded from the bundled variable font at `res/font/inter.ttf` and registered at weights 400, 500, 600, and 700. `CyberWeekTypography` populates all Material 3 typography roles and enables tabular/lining numerals. The font's SIL Open Font License is stored in `docs/INTER_FONT_LICENSE.txt`. `docs/DESIGN_RULES.md` contains the supplied visual specification; `docs/DESIGN_SYSTEM.md` describes its implementation.

## Data and feature boundaries

There are no ViewModels, data repositories, backend clients, authentication flows, or persistence layer. Do not treat the user-supplied PDF's example name, photograph, schedule, or navigation labels as verified app data. Add feature and data boundaries only when confirmed product flows and trusted sources require them; keep the existing single module until there is a reason to split it.
