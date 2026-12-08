# Phase 17 validation

## Code-level checks

- Navigation model test asserts Gallery is a drawer entry exactly once and Chat Room is a single drawer entry.
- Bottom-navigation UI test asserts the displayed destinations remain Home, Agenda, Questions, Social and that Gallery is absent from the bar.
- Profile UI test verifies saved Room-profile values, installed version, and omission of Accounts/Change Password; profile model tests also verify existing QR privacy filtering. No default attendee data was added.
- Connections UI test covers title-row search expansion, filtering, closing, and restoring the complete locally saved list.
- Chat Room UI test verifies the no-messaging-service explanation and absence of implied active conversations.
- Existing Networking tests continue to cover QR consent filtering, profile conversion, search/sort/removal logic, and QR actions.

## Build and test results

- `./gradlew.bat testDebugUnitTest assembleDebug`: passed. Debug APK assembled and full unit suite completed successfully.
- `./gradlew.bat compileDebugAndroidTestKotlin`: passed; focused UI instrumentation sources compile.
- Full unit test suite: passed.
- `git diff --check`: passed.
- Instrumentation tests: not run. SDK `adb.exe` was located, but its device list was empty.

## Device verification and limitations

Instrumentation test sources compile, but runtime UI assertions and visual device review remain unverified because no device/emulator is connected. Messaging remains unavailable until a verified backend is configured. Profile and connection data remain local and unsynced.
