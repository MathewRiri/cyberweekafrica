# Phase 15 — Validation

## Automated checks

| Check | Result |
|---|---|
| `./gradlew.bat testDebugUnitTest assembleDebug` | Passed |
| `git diff --check` | Passed (line-ending warnings only) |
| `./gradlew.bat compileDebugAndroidTestKotlin` | Passed |

Focused test coverage includes the shared 12 dp button token; Home partner names with omitted descriptions; 2027 event date and `ROI` copy; FAQ date/theme answer wording; the Agenda card click without a redundant CTA; and the bottom bar's width, destination labels, selection state and navigation callbacks.

## Device verification

Connected emulator: Medium Phone API 37 (`emulator-5554`). The full `connectedDebugAndroidTest` run failed overall: 26 of 32 tests passed, including all focused Phase 15 suites (Home, Agenda, Networking actions, onboarding/About and bottom navigation). Six existing or out-of-scope tests failed across `MainActivityPhaseFourTest` (2), `GlobalNavigationDrawerTest` (2), `NetworkingProfileSetupTest` (1) and `SpeakerDirectoryScreenTest` (1). Device instrumentation therefore does not pass as a whole; this is distinct from the successful unit, build and Android test source compilation checks.

## Source review

- Current event identity: October 26–29, 2027; theme `ROI`, as supplied by the user.
- Older source discrepancy: the checked-in brochure and Agenda JSON retain October 2026 event/session dates and different programme themes. Session content remains unchanged and the Agenda screen labels its 2026 source.
- Home partner data: the existing verified partner catalogue only; Home entries contain names without descriptions.
