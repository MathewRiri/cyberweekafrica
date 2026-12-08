# Phase 19 validation

## Code-level checks

- Logo: inspected the existing PNG as 1500×1500 RGBA with transparent pixels; the splash composition still includes the `splash_background` resource and displays the same logo asset without an opaque backing surface.
- QR consent: unit coverage verifies name-only opt-out, full-share of populated fields, no empty values, latest saved values, and unchanged legacy per-field behavior when the master choice is NULL. A Compose instrumentation test covers the switch and confirms that broadening legacy partial consent requires a confirmation.
- Storage: Room 4→5 migration adds nullable `shareAllFieldsInQr` without rewriting old `publicFields`; the instrumentation migration check asserts legacy rows remain NULL.
- Chat: the screen states that no verified sign-in/messaging setup exists and has no send control or fabricated conversation state. Existing Firebase tests remain offline unit tests; no live Firebase access was attempted.
- Venue map: tests cover the verified KICC Amphitheatre name, Harambee Avenue/Nairobi address, and Maps search action; no coordinates or directions are embedded.
- Version: unit test checks `V1.1.16` formatting; Gradle config sets `versionName = "1.1.16"` and increments `versionCode` to 2.
- Navigation: Gallery remains the single Gallery drawer route. Bottom navigation stays Home, Agenda, Questions, Social, Chat in its current order; the venue map is in the drawer and does not change the bar.

## Test and build results

- `./gradlew.bat testDebugUnitTest assembleDebug`: **passed**. All 73 unit tests passed (0 failed, 0 skipped), and the debug APK assembled.
- `./gradlew.bat compileDebugAndroidTestKotlin`: **passed**; instrumentation test sources compile.
- `git diff --check`: **passed** with no whitespace errors. Git printed existing LF/CRLF conversion notices for modified working files.

## Firebase and device verification

Firebase Emulator tooling is not configured. `adb` is not available in this environment, so connected-device availability could not be queried and instrumentation tests were not run. Chat was not tested against live Firebase or production data. The Firebase Console sign-in provider, Firestore database, and deployed security rules remain unverified.

## Remaining limitations

- Messaging is unavailable until Firebase Console setup, accepted-connection verification, secure Firestore rules, direct-message repository operations, and emulator/end-to-end validation are implemented.
- The venue action opens a Maps search; it does not provide an embedded map or verified conference-specific directions.
- The brochure does not establish event-specific Amphitheatre room, entrance, or floor directions.
