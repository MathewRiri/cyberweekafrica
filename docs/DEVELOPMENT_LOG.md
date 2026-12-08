# Development log

## Task 02 â€” Design system and application foundation

Implemented on 3 December 2026, initially using the prior Manrope/purple system. The visual system was subsequently updated to the supplied design rules below.

### Delivered

- Added a CyberWeek purple/lavender token palette, semantic status colors, spacing and corner scales, explicit light/dark Material 3 color schemes, and a system-default theme mode.
- Bundled the Manrope variable font and SIL Open Font License; mapped the 200â€“800 weights and all Material 3 typography roles to Manrope.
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

## Task 04 â€” Home screen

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

## Supplied design-rule update

Applied `docs/DESIGN_RULES.md`, copied from the user-provided `DESIGN (2).md`, as the current visual source of truth. Updated the app palette to warm paper and forest green, switched typography from Manrope to bundled Inter with tabular/lining numerals, adopted Phosphor icon weights, adjusted shared component shapes/surfaces, and restyled navigation as a floating icon-only pill. Replaced unused starter purple/teal color resources with matching paper, ink, forest, and semantic status resources. The five existing destinations and raised Assistant treatment are preserved.

### Verification

- `./gradlew.bat assembleDebug` succeeded.
- `./gradlew.bat connectedDebugAndroidTest` succeeded on the API 37 medium-phone emulator.
- Inspected rendered Home screenshots in light and dark themes on the API 37 emulator. The palette, typography, card surfaces, and five-item floating bar are visible in both modes; the lower Home content is scrollable behind the floating bar.
- `git diff --check` passed. No changes were committed or pushed.

### Home screen review follow-up

- Kept the Home feature screen-only, with no Agenda or Assistant feature implementation. My Agenda and programme actions select the existing Agenda destination; the raised bottom-navigation Assistant control selects Assistant; unfinished quick-access actions and notifications show an unavailable snackbar.
- Moved the floating navigation's selected and inactive icon treatments into shared palette tokens and expanded UI tests to cover all four quick-access rows.
- Configured transparent edge-to-edge system bars to follow system light/dark mode so status and gesture navigation icon contrast matches the active theme.
- No official logo asset was present under `app/src/main/res`; the Home header uses a typographic CyberWeek Africa identity and does not imitate a logo.

## PDF screenshot layout adaptation

- Used `CWA-APP SCREENSHOTS.pdf` as a layout reference: compact brand header, editorial welcome, prominent feature card, agenda panel, partner/sponsor section, and a central raised navigation action.
- Reworked the hero as a solid forest-green card using the design-rule tokens. No PDF speaker photo or unverified event text was copied into the app.
- Changed the programme preview to a compact agenda row with an unpublished state, added a partner listings empty state, and changed quick access to a divided editorial list.
- Removed the separate Assistant shortcut card; the raised Assistant destination remains the clear entry point.
- The reference shows a named greeting, speaker image/session, dated agenda items, and different navigation labels. Those details were not carried over because they are not verified app content and the agreed five destinations remain unchanged.
- `./gradlew.bat assembleDebug connectedDebugAndroidTest` succeeded on the API 37 medium-phone emulator. Tests cover unpublished states, Agenda navigation, all quick-access actions, notifications, and the five bottom destinations.
- Inspected light/dark emulator screenshots and layouts at simulated 360 dp and 450 dp widths. `git diff --check` passed. No commits or pushes were made.

## Phase 3 â€” Agenda, programme data, and My Agenda

### Implemented

- Added the dedicated `feature/agenda` screen and connected it to the existing Agenda destination. The bottom navigation remains exactly Home, Agenda, Assistant, Questions, and Social; the Assistant control and five-item layout remain unchanged.
- Bundled 74 timetable rows transcribed from the supplied source-content Markdown: 19 Tuesday, 22 Wednesday, 23 Thursday, and 10 Friday. Each entry retains its original time label, source page, title, and schedule attribution. The screen presents timed items in chronological order and does not fill source gaps or overlaps.
- Added typed event-day/session/theme/format/filter models, a local source-asset reader, four day selectors, search over all four days, combined day/theme/type filters, a reset action, session detail sheets, and a saved-only My Agenda view.
- Added local Room saved-session storage. Primary-key inserts prevent duplicate saves; timed same-day overlaps are rejected with an explanatory message; saved entries can be removed and persist locally.
- Added the original brochure, the supplied transcription, and its extraction note under `docs/source/`, and created `docs/AGENDA_SOURCE_VALIDATION.md` describing counts, classification limits, and entries requiring organizer review.
- Updated `docs/APP_ARCHITECTURE.md` and `docs/DEVELOPMENT_ROADMAP.md` to match the actual Agenda and storage implementation.
- Added Room and KSP using new version-catalog entries without changing existing AGP, Kotlin, SDK, or Compose BOM versions. Enabled the AGP compatibility setting needed for KSP-generated sources with this project's built-in Kotlin configuration.

### Verification

- `./gradlew.bat assembleDebug` succeeded after adding the Material 3 bottom-sheet opt-in.
- Added JVM tests for four-day coverage, combined search/filter behavior, and overlap detection, plus Android Compose tests for day switching, all-days search, session details, and light/dark composition. A Room instrumentation test covers duplicate prevention, persistence across database reopen, and removal.
- `./gradlew.bat testDebugUnitTest` succeeded. `./gradlew.bat connectedDebugAndroidTest` succeeded on the API 37 Medium Phone emulator (12 instrumentation tests passed). The explicit final `./gradlew.bat assembleDebug` also succeeded.
- Inspected actual Agenda screenshots from the API 37 Medium Phone emulator in light and dark modes. The four day selectors, search/filter controls, timeline cards, theme contrast, and floating five-item navigation rendered as expected. Screenshots were kept in the temporary directory, not the repository. No commit or push was made.

### Source limits

- The source transcription's own note flags incomplete descriptions and uncertain speaker-directory captions. Schedule attributions are displayed as printed; no individual speaker profiles or guessed per-session pillar mappings are generated.
- Day-one's apparent gap, day-two's ten-minute gap, day-three's overlap, and day-four's out-of-order and overlapping rows are recorded in the validation report. A corrected programme requires confirmation from the event organizer.

## Phase 4 â€” Speaker directory and Home featured programme

### Implemented

- Imported 47 page 4 directory names into `cyberweek_2026_speakers.json` and added a `SpeakerDirectorySource` reader plus profile data fields for source caption, optional bio/portrait references, and related programme IDs.
- Added a searchable speaker directory and profile view nested under Agenda. It uses the existing Inter / warm-paper / forest-green theme and Phosphor search icon. Missing portrait assets render initials; absent biography fields are omitted. The directory is reachable from Home and Agenda without adding a bottom-navigation destination.
- Added 40 explicit speaker-to-session references across 26 programme rows. The links use names printed in the agenda title or attribution and resolve to existing session IDs.
- Replaced the Home unpublished programme preview with a featured card selected from the shared agenda asset. The Day 1 item resolves to `p7-22`, shows its published date, time, and Secretariat attribution, and opens that session in Agenda's existing detail sheet. Status is calculated from date/time in Africa/Nairobi rather than hardcoded.
- Added speaker source validation notes, including page 4 caption uncertainty, absence of bios and standalone portrait files, and the limits on speaker/session links.

### Verification

- Added tests for the programme status boundary cases, source speaker count/search/profile navigation, portrait fallback, linked session IDs, Home session-detail routing, and preservation of the five bottom-navigation destinations.
- `./gradlew.bat testDebugUnitTest connectedDebugAndroidTest assembleDebug` completed with a Gradle `BUILD SUCCESSFUL` result, and the unit-test task ran. The connected test runner did **not** execute instrumentation tests: it found a connected CPH1909 Android 8.1 device, then failed to install the debug APK because `com.cyberweekcompanion.app` was already installed (`INSTALL_FAILED_ALREADY_EXISTS`). The generated connected-test report contains 0 tests. The debug APK was assembled successfully.
- `git diff --check` passed. No emulator screenshot was inspected in this milestone.
- No commit or push was made.

### Source limits

- Data was imported from the supplied Markdown transcription. The extraction note says page 4 portrait/caption alignment should be verified with the source owner; the page image was not independently rendered during this pass.
- No biographies or individual portrait assets are present in the supplied data/project. Three captions have specific legibility gaps described in `SPEAKER_SOURCE_VALIDATION.md`.

## Phase 5 - Networking and QR-based connections

### Implemented

- Connected Networking to the existing Social destination and retained all five bottom navigation destinations.
- Added local attendee profile editing with required name and optional profile fields, field-level QR visibility choices, and local profile/connection deletion.
- Added version 1 QR payload encoding, validation and generation, QR PNG sharing, shareable profile copying, CameraX preview/ZXing scan flow, permission requested only after the user starts scanning, manual payload fallback, and confirmation before a scanned connection is saved.
- Added Room networking profile and connection entities with insert-once duplicate prevention, search, connection detail, removal, and date ordering. Room version 1-to-2 migration creates only the new networking tables and retains saved Agenda data.
- Reused existing Agenda entries for published titles containing networking, with links back to their original session detail. No networking event data was duplicated or invented.
- Added docs/NETWORKING_IMPLEMENTATION.md and updated architecture and roadmap documentation.

### Verification

- JVM tests cover payload field consent, malformed and unsupported payloads, empty names, and invalid URLs.
- ./gradlew.bat testDebugUnitTest assembleDebug passed. The networking payload suite passed all 5 tests, including QR image round-trip and payload capacity checks; existing unit tests passed.
- ./gradlew.bat testDebugUnitTest connectedDebugAndroidTest assembleDebug ran unit tests and assembled both debug APKs successfully, then stopped at connectedDebugAndroidTest with No connected devices. The new Room persistence/duplicate instrumentation test and existing UI/navigation instrumentation tests were not executed. Camera scanning, permission interactions, light/dark rendering, and screen-size checks also need a connected emulator or device.
- Checked the bundled agenda JSON: it contains 11 existing titles with network across Days 1 to 3. The Networking preview consumes those rows and links original IDs to Agenda. git diff --check passed. No commits or pushes were made.

## Phase 6 - Exhibition Centre and digital stamp collection

### Implemented

- Connected the Home Exhibition Centre quick-access row to a nested exhibition flow; the five-item bottom navigation remains unchanged.
- Added an exhibitor directory with combined text/category filtering, source-field detail layout and neutral Phosphor fallback. The verified exhibitor count is zero; no organizations, categories, booths, locations, websites, or map were invented.
- Reused the two existing Agenda rows whose titles mention the exhibition, including the Day 1 VIP exhibition visit attribution.
- Added a local stamp-note prototype with entered labels, collected/uncollected states, item details, timestamped collection history, progress over the user's own labels, and duplicate prevention. It is explicitly not proof of attendance and does not administer the source's prize activity.
- Added Room v3 entities and the 2-to-3 migration for exhibitors and personal stamp notes. Saved Agenda and networking data remain in the existing database.
- Added `docs/EXHIBITION_IMPLEMENTATION.md` and `docs/EXHIBITION_SOURCE_VALIDATION.md`; updated architecture, roadmap and this log.

### Verification

- `./gradlew.bat testDebugUnitTest assembleDebug` succeeded. The three exhibition model tests passed for combined search/category filtering, progress calculation, and stable distinct stamp identifiers; existing unit tests also passed.
- `./gradlew.bat compileDebugAndroidTestKotlin` succeeded, compiling the stamp persistence/duplicate test, 2-to-3 data-preservation migration test, and Home-to-Exhibition navigation test. No connected emulator/device was available to execute these instrumentation tests, UI navigation, or rendered theme/screen-size checks.
- Checked the source transcription and Agenda asset: zero verified exhibitor records, zero categories and maps; two Agenda titles explicitly mention an exhibition. `git diff --check` passed. No commits or pushes were made.

## Phase 7 - Partners and sponsors

### Implemented

- Added a bundled, immutable directory of 9 source-verified partner organizations. No sponsor names, tiers, or official web/social links were supplied, so none were added.
- Added searchable partner directory, the only source-supported category filter, organization detail views, source page references and notes for transcription limitations.
- Connected the Home section preview and quick-access row to the same loaded catalog and nested directory. The five bottom destinations remain unchanged.
- No Room schema change or migration was necessary; the content is static event data.
- Added focused parser field-mapping, search/filter, and empty-result unit tests plus implementation and source-validation documentation. The bundled JSON was independently checked for nine records.

### Verification

- `./gradlew.bat testDebugUnitTest assembleDebug` passed: all 17 JVM tests passed and the debug APK assembled. The partner tests cover parser field mapping, combined search/category behavior, and empty results.
- `git diff --check` passed. No connected device or emulator was listed by `adb devices`; instrumentation was not executed. A separate attempt to compile Android test sources could not start because the wrapper tried to download Gradle 9.6 and network access was denied. No schema migration was introduced.

## Phase 8 - Notifications

### Implemented

- Connected Home's existing bell to a Notifications screen with unread badge, read/unread history, mark-one/read-all actions, and notification details. It does not add a bottom destination or fabricate event announcements.
- Added local notification preferences for the master switch, agenda reminders, reminder lead time, networking updates, and general announcements. Networking and announcement switches are preferences only because no live source/backend is connected.
- Added per-saved-session reminder selection in Agenda session details. Schedules are created from existing saved Agenda records and official programme times, with an Africa/Nairobi time-zone calculation; missing/expired times are ignored. Removal cancels its alarm.
- Uses explicit immutable PendingIntents with AlarmManager `setAndAllowWhileIdle`, reminder and event-information channels, and boot/package-replacement reconciliation. Notification taps open the corresponding Agenda session detail.
- Notification history, read state, preferences and scheduling selections use app-private SharedPreferences JSON. Room remains at version 3; no migration or schema export change was required, preserving all existing data.
- Added model/repository tests for read state, persistence, duplicate history prevention, saved-session filtering, interval handling, Nairobi time conversion and invalid/past times.

### Verification

- `./gradlew.bat testDebugUnitTest assembleDebug` passed: 21 JVM tests and debug APK assembly succeeded. `git diff --check` passed.
- No Android device or emulator was connected; instrumentation and actual notification delivery, runtime permission prompts, reboot restoration, theme rendering and tap-through behavior were not device-verified. AlarmManager is inexact by design and may defer delivery.
## Phase 9 - FAQ and Event Assistant

### Implemented

- Replaced the existing Assistant placeholder with a local FAQ/Event Assistant: welcome, suggested questions, separate question/answer bubbles, keyboard-send text input, scroll-to-latest, follow-ups, new conversation, source labels, confidence and in-app actions.
- Adapted the existing agenda, speaker, partner and Room-backed exhibition catalogues. Networking questions reuse the event programme's published network-title filter. The feature adds no second agenda or speaker catalogue.
- Added keyword/phrase matching for event overview, dates/venue/theme, agenda/day/time/session queries, speaker lookup, partners versus sponsors, exhibition/stamp information, networking programme and published general arrangements. Unknown or unsupported facts return a low-confidence fallback.
- Answers cite source category/pages when available; linked actions open existing Agenda sessions, speaker profiles/directory, Partners & Sponsors, Exhibition Centre or Social/Networking.
- Conversation turns are held in memory and cleared when leaving the feature or starting a new conversation. No backend, AI API, API key, network call or question transmission was added.
- Added `docs/ASSISTANT_IMPLEMENTATION.md` and `docs/ASSISTANT_SOURCE_VALIDATION.md`; updated architecture, roadmap and this log.

### Verification

- `./gradlew.bat testDebugUnitTest assembleDebug` passed: 33 JVM tests and debug APK assembly succeeded.
- The connected instrumentation task was attempted because a device was listed. Gradle compiled Android test sources, but Android Test Runner did not execute tests: it could not install `app-debug.apk` over the existing package (`INSTALL_FAILED_ALREADY_EXISTS`) and reported an unknown test-package uninstall. No app data was uninstalled. Device UI behavior remains unverified.
- `git diff --check` passed. No commit or push was made.

## Phase 10 â€” Account, profile & personalisation

### Implemented

- Added a nested Account hub from the existing Home header. The five bottom destinations are unchanged.
- Account reads and edits the existing Room Networking profile and reuses its profile editor, QR screen, `publicFields` visibility settings, and versioned QR encoder. The Account view shows which fields are approved for sharing; saved edits become the source for the next QR.
- Added persisted System/Light/Dark selection using the existing `ThemeMode` and theme implementation. Theme preference uses a small app-private SharedPreferences store.
- Integrated the existing notification settings/history screen and repository, and linked to the existing My Agenda list with its saved-session count. Connection count also comes from the existing Networking DAO.
- Added separate confirmed actions to clear notification history, reset appearance/notification preferences, or clear only the local Networking profile and connections. Reset cancels tracked reminder alarms and retains notification history and attendee records. No misleading conversation-history action is shown because Assistant conversations are not persisted.
- No Room entities or migrations changed. Added Account implementation and validation documentation.

### Verification

- Focused tests cover theme preference persistence/fallback, shared profile model consistency, latest saved field selection in QR payloads, separate notification-history clearing, and confirmation gating for destructive actions.
- `./gradlew.bat testDebugUnitTest assembleDebug` passed: 40 JVM tests, with debug APK assembly successful. `git diff --check` passed.
- Device/emulator availability and UI verification are recorded in `ACCOUNT_PROFILE_VALIDATION.md`.

## Phase 11 â€” Onboarding, first launch, global menu & app guidance

### Implemented

- Added a first-run welcome using the supplied CyberWeek Africa logo. Phase 12 removes the six feature pages while preserving Skip/Continue and the optional profile/notification education flows.
- Added optional local profile introduction using the existing Networking editor and Room profile, plus optional reminder education that links to existing notification settings. Onboarding does not request notification or camera permission; those prompts remain tied to feature actions.
- Persisted onboarding completion/skip, profile introduction outcome, notification education, and feature-specific guidance dismissal in SharedPreferences. Existing installations bypass onboarding using install/update timestamps. Account can replay the introduction without clearing any user data.
- Wrapped the app shell in a Material 3 modal drawer with Account, Explore the Event and App sections. The Home bell/profile controls were replaced with one accessible hamburger. Drawer routes reuse existing destinations/screens, including the existing speaker, partner, exhibition, Social/Networking, local Assistant FAQ and Account settings. The badge observes the current notification repository state.
- Added About with the app version and brochure-verified dates, KICC venue and theme. No unprovided copyright owner, policy link, terms or contact detail is invented. The supplied logo is bundled as `drawable-nodpi`.
- Preserved exactly five bottom destinations and made no database or dependency changes. Added onboarding and validation documentation.

### Verification

- Unit tests cover startup/upgrade/skip/replay states, optional profile and permission education, drawer menu structure and notification badge behavior. The required test/build command passed with 46 JVM tests.
- `./gradlew.bat compileDebugAndroidTestKotlin` passed, compiling updated Home header, drawer selection/system-Back, onboarding and About Compose tests. `adb devices` listed no connected device or emulator, so instrumentation did not run. `git diff --check` passed.

## Phase 12 — Contextual guidance, Home and Agenda refinements, Questions

- Replaced the six feature explanation pages with the existing branded welcome followed by the preserved optional profile and notification education flows.
- Added per-feature dismissal persistence in onboarding SharedPreferences and inline contextual callouts on Agenda, Networking, Exhibition Centre and Assistant.
- Removed Home's speaker preview and “A quick way around” card and its associated logic.
- Updated Agenda with a search toggle/inline field beside Filters and My Agenda; removed the standalone date and Browse speakers action.
- Implemented Questions on top of the existing local Assistant knowledge adapter, matcher, repository, source attribution and actions. Unsupported questions are explicitly unavailable from current event content.
- Kept the five bottom destinations and made no Room schema or permission changes. Added focused dismissal persistence coverage and updated fallback coverage.
- Validation outcomes are recorded in `PHASE12_VALIDATION.md`.

## Phase 13 — Networking profile & visual refinements

- Added a persisted fresh-install-only profile requirement using the existing onboarding SharedPreferences state and Room `networking_profile` row. Continue and Skip from the welcome both lead to required setup if no profile exists; the editor has no Back/Skip route while required. Existing-user upgrades remain bypassed, and existing profiles satisfy the check.
- Reused `ProfileEditor`, `NetworkingProfile`, the existing profile DAO and `publicFields`. Name remains the only required profile value. Setup explains local storage and that profile details are not verified. No Room migration or data reset was added.
- Refreshed Social to feature the latest saved consent-filtered QR on its landing screen, with scan instructions, share-image, copy-profile, edit, QR details and scan actions. QR ink uses the shared near-black primary token.
- Removed the Social “Networking in the programme” Agenda list. Agenda records and other Agenda behavior remain unchanged.
- Refreshed My Connections with the local profile name/count, search, newest-first ordering, saved name/title/organisation/date, initials, existing details and removal behavior, and a local-only empty state.
- Changed shared primary ink to near-black for light mode and warm light ink for dark-mode contrast, retaining paper surfaces and warning/error colors. Updated design documentation and added Phase 13 implementation/validation docs.
- Validation results and device availability are recorded in `PHASE13_VALIDATION.md`.

## Phase 14 — App content & interface refinements

- Removed the separate Assistant screen and navigation destination. Questions remains the only FAQ/event-information screen and continues to use the checked local event matcher and verified source answers. Updated the drawer route and Account copy; no AI claim is made.
- Added labeled Phosphor icon actions for Share QR, Copy profile, Edit profile and QR details on Networking. They reuse the saved local profile, consent-filtered QR, sharing and copy behavior.
- Home now shows up to three individual verified partner records from the existing catalogue, with an empty/error state and centered View all partners action. Added a centered View Agenda button and corrected Networking/Partners quick-access routes.
- Kept bundled Inter and the existing Phosphor icon dependency; no typography or icon dependency was added or upgraded.
- Phase 14 implementation and validation details are in `PHASE14_IMPLEMENTATION.md` and `PHASE14_VALIDATION.md`.

## Phase 15 — Shared surfaces, event identity and navigation

- Exposed `CyberWeekCorners.button` as the shared 12 dp radius for filled and tonal buttons. Existing cards, fields, dialogs and other non-button surfaces keep their established radii.
- Home partner cards now show names only, sourced from the existing partner catalogue. The existing maximum of three featured records and directory route remain.
- Updated Home, onboarding, About and Questions event identity to October 26–29, 2027 and the exact theme wording `ROI`. No expansion of the theme acronym was added.
- Preserved the brochure-derived 2026 session data, removed the redundant Home featured-session CTA while retaining whole-card clicks, and labeled the schedule source/discrepancy.
- Expanded the bottom navigation to the available width with labels below icons, selected states, and the current four destinations.
- Phase 15 implementation and validation are recorded in `PHASE15_IMPLEMENTATION.md` and `PHASE15_VALIDATION.md`.

## Phase 16 — Splash, navigation and Gallery

- Added the user-provided splash photo unchanged behind the existing logo; removed splash copy and Skip and added a full-width white Get Started action.
- Added a shared labeled hamburger and contextual back arrows to the app shell and internal feature controls; styled the drawer identity header with the existing rounded theme surface.
- Added Gallery as the fifth bottom destination, with one external Google Photos action for each of the four supplied day links. No thumbnails or collection details are fabricated.
- Kept existing Inter typography, Phosphor icons, Material 3 styling and dependencies.
- Validation outcomes are recorded in `PHASE16_VALIDATION.md`.

## Phase 17 — Profile, navigation and Chat Room

- Moved Gallery from the bottom bar to the global drawer while keeping Home, Agenda, Questions and Social in their existing relative order and using the same Gallery route.
- Updated Account & Profile with Questions/help and the installed app version; existing saved local profile values, QR consent, notification preferences, theme, Agenda links and local data controls remain. Accounts, password changes, authentication and logout were not introduced.
- Removed the Social/CyberWeek heading block from Networking. Kept local QR actions, consent, scanning, profile editing, and connection management.
- Moved My connections search behind an accessible title-row toggle with clear and close behavior; local filtering and newest-first ordering remain.
- Added a drawer Chat Room destination with an explicit no-messaging-service empty state. No conversations, attendee data, message controls, backend or dependency were added.
- Added navigation, profile privacy, Connections search, and Chat Room coverage. See `PHASE17_IMPLEMENTATION.md` and `PHASE17_VALIDATION.md`.

## Phase 18 — Chat navigation and profile refinements

- Added Chat after Social in the five-item bottom navigation and routed it directly to the existing truthful Chat Room empty state. Gallery remains in the drawer; Chat is no longer duplicated in the drawer.
- Removed the Profile Visibility block from Account & Profile and moved appearance, notification access/history, preference reset, and onboarding controls into App Settings. The drawer still opens App Settings directly.
- Reworked profile creation/editing labels and retained the existing mapped data, including Professional interests. Added multiple social-link rows with Add link and remove actions.
- Added a separate QR sharing section below profile fields and links. Optional fields remain private until selected, Full names are always included, and the QR screen uses the latest saved values.
- Added Room v4 social-link columns with a non-destructive 3-to-4 migration. Existing website values and consent are preserved and shown in the editable links list. QR format v2 carries consented social links while version 1 codes remain readable.
- No messaging backend is configured; Chat explains that sending is not connected and has no send controls or fabricated conversations. Phase 18 implementation and validation are documented in `PHASE18_IMPLEMENTATION.md` and `PHASE18_VALIDATION.md`.

## Firebase SDK foundation

- Added the Google Services Gradle plugin 4.6.0 and Firebase Auth/Firestore main modules through the version catalog. Used BoM 34.19.0 because BoM 35.2.0 selected Auth 25.0.0 compiled with Kotlin metadata 2.4.0, incompatible with the project's pinned Kotlin 2.2.10; Kotlin was not upgraded.
- Verified `app/google-services.json` is valid and its registered package matches the app ID without exposing its contents.
- Added a Firebase data-layer repository for future user-scoped connection-request and private-conversation collections, plus typed error mapping. It does not sign users in or transfer Room data.
- No local Firebase rules or CLI project files were present. Console state and deployed rules remain unverified; no cloud resources or rules were changed. See `FIREBASE_FOUNDATION.md`.

## Phase 19 — Chat foundation, profile sharing and venue map

- Retained the existing transparent logo and removed only its opaque splash backing surface; kept the supplied splash photo unchanged.
- Replaced profile-field QR controls with a single master switch. Added nullable Room v5 migration state so legacy per-field consent remains intact until edited; broadening legacy partial consent asks for confirmation. Empty values and credentials are never shared.
- Chat continues as a clearly unavailable no-send screen because Firebase sign-in provider, Firestore database/rules, and DM operations are not verified. No attendee or local profile data is uploaded.
- Added the KICC Amphitheatre map screen to the global drawer. The Maps search uses the KICC-published venue name and Harambee Avenue address; no embedded Maps SDK, coordinates, or unverified directions were added.
- Bumped Android version to 1.1.16 / versionCode 2 and formats user-visible version labels with `V`.
- Phase 19 implementation and validation are documented in `PHASE19_IMPLEMENTATION.md` and `PHASE19_VALIDATION.md`.
