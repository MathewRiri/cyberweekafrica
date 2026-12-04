# Phase 11 validation

## Verified by code and unit tests

- Fresh install startup shows onboarding; completion and skip are persisted. Existing installs are identified by `lastUpdateTime - firstInstallTime > 60 seconds` and bypass first-run onboarding.
- Optional profile intro is suppressed when a profile exists, can be skipped, and reuses the Networking profile editor and Room record.
- Notification education is distinct from permission. It is shown after completed onboarding once, can be skipped, and opens existing notification preferences without requesting permission. The user action in Notifications remains the permission request point.
- Camera permission remains deferred to the existing scan action.
- First-use hint dismissal and notification-education state persist. Replay changes introduction flags only.
- Drawer model includes Account, Explore the Event and App sections; menu items use existing screens/routes, and the model does not duplicate a bottom destination by label. FAQ opens the existing Assistant feature.
- Notification badge reads the existing repository unread count; zero hides it and values above 99 render as `99+`.
- `AppDestination` remains exactly Home, Agenda, Assistant, Questions and Social.
- About uses the app version and brochure-sourced event facts. No unsupported legal/contact links or ownership claims are present.

## Commands and device status

`./gradlew.bat testDebugUnitTest assembleDebug` passed with 46 JVM tests and assembled the debug APK. `./gradlew.bat compileDebugAndroidTestKotlin` passed, including the updated Home-header, drawer, onboarding and About Compose test sources. `git diff --check` passed.

`adb devices` listed no connected device or emulator, so instrumentation was not run. Drawer gestures/system Back, first-install rendering, logo rendering, permission prompts, screen-size behavior and theme rendering remain unverified on-device.

## Limitations

- Upgrade detection uses PackageManager timestamps with a one-minute grace period because this app had no Phase 11 startup marker in earlier releases. No prior user data is changed by this check.
- The Home header is the visible hamburger entry. The Material drawer remains swipe-openable from the other screens; their screen-specific headers are left intact.
- The current Questions bottom destination remains the pre-existing placeholder. The drawer's FAQ item routes to the implemented local Assistant rather than creating a duplicate FAQ screen.
- Policy links, verified copyright/ownership details and legal text have not been supplied; About contains no fake links.
