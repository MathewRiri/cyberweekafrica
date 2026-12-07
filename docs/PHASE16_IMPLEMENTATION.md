# Phase 16 — Splash, navigation and Gallery

## Delivered

- Added the supplied `C:\Users\WODEX.NET\Desktop\splash screen.jpg` unchanged as `app/src/main/res/drawable-nodpi/splash_background.jpg`. The first-run splash uses it edge to edge behind the existing CyberWeek Africa logo. Removed the splash copy and Skip option. A white, black-text, full-width **Get Started** button continues onboarding with the standard Material button focus and pressed behavior and a 56 dp minimum height.
- Consolidated the app hamburger into a shared shell bar so it is available on Home, Agenda, Questions, Social, Gallery, and nested Home destinations. Nested Home destinations and the speaker directory also show a clear back arrow; internal feature return controls now include a left arrow. The drawer identity header uses the app's rounded surface and theme colors.
- Added Gallery as the fifth bottom-navigation destination after the existing Home, Agenda, Questions and Social destinations. The drawer menu remains for secondary destinations; Gallery is accessed from its bottom destination.
- Gallery lists Day 1 through Day 4 as separate actions. Tapping a day sends its supplied `photos.app.goo.gl` URL to Android `ACTION_VIEW`, normally opening Google Photos or a browser. If no installed app can open the link, the screen reports that clearly. No photos, thumbnails or collection contents are generated or bundled.
- Reused the existing Material 3 app bar, button, card, spacing, theme and Phosphor icon systems. Inter remains the bundled app typography; no font or icon dependencies were added.

## Supplied sources

- Splash image: user-supplied file at the Desktop path above, copied into the app drawable resources.
- Gallery collections: the four links supplied in the Phase 16 request, held in `cyberWeekPhotoCollections` as the only Gallery collection source.
- No source gaps affect showing the provided external links. Collection images require Google Photos or a compatible browser/application and network access.

## Tests

Unit coverage checks the exact Gallery link set and day ordering. Compose instrumentation coverage checks the splash logo/Get Started-only interface, Gallery collection action selection, shared app menu/back controls, and bottom-navigation labels/callbacks. Results are recorded in `PHASE16_VALIDATION.md`.
