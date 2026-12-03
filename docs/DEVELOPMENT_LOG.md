# Development log

## Task 02 — Design system and application foundation

Implemented on 3 December 2026.

### Delivered

- Added a CyberWeek purple/lavender token palette, semantic status colors, spacing and corner scales, explicit light/dark Material 3 color schemes, and a system-default theme mode.
- Bundled the Manrope variable font and SIL Open Font License; mapped the 200–800 weights and all Material 3 typography roles to Manrope.
- Added reusable button, icon button, event card, section header, filter chip, search field, empty, loading, and error components.
- Added the five-item bottom navigation foundation with Home, Agenda, raised Assistant, Questions, and Social. Destination selection persists through activity recreation. The shell displays generic placeholders only; it does not implement feature screens or event content.
- Added the Compose Material extended icons dependency without changing Gradle, Kotlin, SDK, or Compose BOM versions.
- Updated `docs/APP_ARCHITECTURE.md` and added this log and `docs/DESIGN_SYSTEM.md`.

### Verification

- `./gradlew.bat assembleDebug` completed successfully after resolving Compose's variable-font API usage.
- Light, dark, and system theme paths are implemented as explicit color schemes and a `ThemeMode` API; there is no settings screen to change the mode at runtime.
- The bundled variable font is referenced in `FontFamily` with explicit weight settings from 200 to 800, and the full Material 3 typography scale references that family.
- Reviewed the reusable component definitions and five-item navigation shell in source. Device-level rendered checks were not available in this build-only verification.

### Known limits

- The app has no visual reference file in the repository; the task's lavender/purple direction informed the new token set.
- The bottom bar is a selection shell rather than a navigation graph. Screens, back stack, deep links, preferences UI, event data, and feature behavior are outside this task.
- Device-level visual checks across screen sizes and system theme settings require an emulator or physical device; build verification alone does not confirm rendered appearance.

## Task 04 — Home screen

Implemented on 3 December 2026.

### Delivered

- Added the scrollable Home screen at `ui/feature/home/HomeScreen.kt`, using the existing Manrope typography, theme tokens, shared components, and five-item navigation.
- Added a text-only CyberWeek Africa wordmark because the repository contains no official logo asset; the available launcher artwork is generated Android template art.
- Added the approved hero copy and programme CTA, a verified-programme unpublished state, quick-access tiles, FAQ Assistant shortcut, notifications action, and announcements empty state.
- Connected programme/My Agenda actions to the existing Agenda destination and Assistant shortcut to Assistant. Networking, Exhibition Centre, Sponsors and Exhibitors, and notifications show snackbar unavailable states.
- Added Compose instrumentation tests covering empty states, Agenda actions, unavailable actions, and the exact five-item navigation destinations.

### Verification

- `./gradlew.bat assembleDebug` succeeded.
- `./gradlew.bat connectedDebugAndroidTest` succeeded on the API 37 medium-phone emulator; all Home and navigation tests passed.
- Reviewed emulator screenshots in light and dark themes and at a simulated 360 dp viewport width. The screen scrolls and the lower sections remain reachable; no emulator screenshots are committed.

### Known limits

- Agenda, Assistant, Questions, and Social remain generic placeholder destinations; this task did not implement those screens.
- No official programme data, announcements, or logo asset were present, so the Home screen uses deliberate unpublished/empty states and a typographic brand treatment.
- The 360 dp check used display-size emulation on the available API 37 AVD, not a separate physical device.
