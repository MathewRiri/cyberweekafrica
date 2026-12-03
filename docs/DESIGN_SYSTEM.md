# CyberWeek Africa design system

## Direction

The interface uses a calm conference-app visual language anchored in lavender and purple. Material 3 supplies accessible component behavior and theme slots; explicit CyberWeek palette, Manrope typography, shared layout tokens, restrained borders, and a raised Assistant navigation control provide the app identity. The repository contained no `design.md` or additional visual references at implementation time.

## Color tokens

`ui/theme/Color.kt` defines `CyberWeekPalette` for the primary and secondary purple, lavender accent, light/dark backgrounds and surfaces, primary/secondary text, borders, and success/warning/error states. `Theme.kt` maps these tokens into complete light and dark Material 3 schemes. Dynamic system color is intentionally not applied so the identity remains consistent. Status colors are exposed through `LocalCyberWeekStatusColors` for state-specific UI.

Components should read `MaterialTheme.colorScheme` and the status color local rather than introducing screen-specific hardcoded colors.

## Typography

Manrope is bundled as a variable TrueType font at `app/src/main/res/font/manrope.ttf`, with the associated SIL Open Font License at `docs/MANROPE_FONT_LICENSE.txt`. `Manrope` defines weights 200, 300, 400, 500, 600, 700, and 800. `CyberWeekTypography` configures all 15 Material 3 text roles. Headings use semibold/bold weights; body copy uses regular; labels use medium/semibold. No application text role uses the platform default font.

## Layout, shapes, and interaction

`CyberWeekSpacing` defines a 4, 8, 12, 16, 24, 32, and 48 dp scale. `CyberWeekCorners` defines 12, 18, 24, and pill-radius values. Buttons have at least 48 dp height; icon buttons are 48 dp; filter chips are at least 40 dp. Controls expose labels or selected semantics where appropriate. Surfaces use theme roles and fine outline-variant borders rather than decorative shadows or gradients.

## Shared components

Implemented in `ui/components/DesignComponents.kt`:

- `PrimaryButton` and `SecondaryButton`, with optional leading icon.
- `IconButton`, with required accessible description.
- `EventCard`, a content-only event presentation that accepts caller-provided title, description, time, location, and optional content slots.
- `SectionHeader`, with optional subtitle and action.
- `FilterChip`, with selected and enabled state.
- `SearchField`, a controlled text field with optional leading and trailing icons.
- `EmptyState`, `LoadingState`, and `ErrorState` for common content states.

These are reusable building blocks; the current app shell does not yet demonstrate every component in a product screen.

## Navigation styling

The custom bottom bar has exactly five items: Home, Agenda, Assistant, Questions, and Social. Assistant sits in a raised 52 dp circular surface to keep it visually distinct. The other items use selected/unselected theme colors. The bar observes system navigation insets.

## Theme modes

`CyberweekCompanionTheme` supports `ThemeMode.LIGHT`, `ThemeMode.DARK`, and `ThemeMode.SYSTEM` (the default). No in-app preference screen is implemented; callers can choose a mode through the theme API.
