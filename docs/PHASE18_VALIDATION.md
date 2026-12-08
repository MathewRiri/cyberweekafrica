# Phase 18 validation

## Code-level checks

- Bottom navigation UI coverage checks Home, Agenda, Questions, and Social remain in order, with Chat appended and Gallery absent.
- Drawer coverage checks Gallery remains a single route and Chat does not have a duplicate drawer entry.
- Chat Room UI coverage checks the unavailable state explicitly says sending messages is not connected.
- Account & Profile UI coverage checks saved profile data remains visible and Profile Visibility, Appearance, Notifications, and App Settings are absent there.
- App Settings UI coverage checks Appearance and Notifications remain available there.
- Profile editor UI coverage checks the requested field labels, Add link, and a separate QR sharing section; the consent test saves multiple links only after explicit selection.
- Unit coverage checks optional QR fields and social links are omitted unless selected, the latest saved values are encoded, and legacy version 1 website QR payloads still decode.
- Room migration coverage checks migration 3→4 adds social-link storage while preserving existing website and public-field values.

## Build and test results

- `./gradlew.bat testDebugUnitTest assembleDebug compileDebugAndroidTestKotlin`: passed.
- Full unit test suite: passed.
- Instrumentation source compilation: passed.
- `git diff --check`: passed.
- Device/emulator status: the SDK `adb.exe` device list was empty, so runtime instrumentation was not run.

## Remaining limitations

No messaging backend is configured, so Chat cannot send messages. Instrumentation sources compile, but runtime UI assertions and visual device review were unavailable because no device or emulator is connected. Saved profiles and connections remain local and are not verified or synced.
