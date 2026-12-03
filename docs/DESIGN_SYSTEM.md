# CyberWeek Africa design system

`DESIGN_RULES.md` is the source specification supplied for this app. Its visual system is applied to CyberWeek Africa without adopting its sample product name or adding unsupported features and data.

## Visual direction

Use the warm-paper and forest-green palette, literary Inter typography, tonal card surfaces, restrained elevation, and Phosphor icons defined in `DESIGN_RULES.md`. Forest is the only decorative accent. Ochre and terracotta are reserved for warning and error states. Avoid pure white/black, gradients, decorative shadows, and card outlines.

## Color and theme

`ui/theme/Color.kt` defines the paper canvas, alternate canvas, surface, three ink levels, forest accents, semantic colors, icon tints, nav ink, and low-opacity shadow colors. `Theme.kt` maps them to explicit light and dark Material 3 color schemes. `ThemeMode.SYSTEM` is the default; LIGHT and DARK are available through the theme API. Dark mode uses warm ink/paper equivalents with a lighter forest accent.

Composables should use `MaterialTheme.colorScheme` and `LocalCyberWeekStatusColors`. Do not hardcode color values in screen components.

## Typography

Inter is bundled at `app/src/main/res/font/inter.ttf`; its SIL Open Font License is in `docs/INTER_FONT_LICENSE.txt`. `Inter` registers weights 400, 500, 600, and 700. `CyberWeekTypography` fills every Material 3 role, uses Inter throughout, and enables tabular and lining numerals with `tnum, lnum`. Micro-caps use uppercase text and 0.14em tracking through `labelMedium`. Bold 700 is reserved for rare emphasis.

## Spacing and shapes

The layout scale in `CyberWeekSpacing` is 4, 8, 12, 16, 24, and 32 dp, with a 24 dp page gutter, 20 dp card padding, and 24 dp section gap. `CyberWeekCorners` uses 6 dp for small badges, 12 dp for icon tiles and controls, 20 dp for every card, and pill/full rounding for chips and the bottom navigation.

## Elevation and surfaces

Cards use the warm surface token on the paper canvas with the specified very low-opacity contact/ambient shadow. They do not use outlines. Surface layers shift from canvas to canvas-alt to surface. The floating bottom navigation is the sole dark chrome surface.

## Iconography

Home and content icons use Phosphor Duotone; utility icons use Phosphor Regular. Navigation icons are Duotone when selected and Regular when inactive. Content icons use 20 dp, utility icons 18 dp, and icon tiles are 40 dp rounded squares with forest tint. The app uses the Compose Phosphor icon package in `app/build.gradle.kts`.

## Shared components

`ui/components/DesignComponents.kt` provides primary/secondary buttons, icon button, event card, section header, filter chip, search field, and empty/loading/error states. Their colors, typography, and shapes come from the theme tokens. Cards use 20 dp corners and 20 dp padding; icon buttons retain a 48 dp touch target around a 40 dp visual control.

## Navigation

`AppBottomNavigation` is a floating 60 dp forest-ink pill with icon-only 44 dp destinations, a tokenized translucent cream selected state, quieter cream inactive icons, regular/duotone variants, and a raised cream circular Assistant control. It retains exactly five app destinations: Home, Agenda, Assistant, Questions, and Social.
