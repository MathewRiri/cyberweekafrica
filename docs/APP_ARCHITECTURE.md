# App architecture

## Project shape

The project remains a single Android application module using the existing `com.cyberweekcompanion.app` namespace and application ID. The app uses Kotlin, Jetpack Compose, Material 3, Kotlin DSL, and the existing Inter / warm-paper / near-black ink design system. Firebase Auth and Firestore SDKs are now configured as an unused backend foundation; no sign-in flow, remote data layer operation, or messaging service is active. See `FIREBASE_FOUNDATION.md` for configuration and Console limitations.

```text
app/src/main/
|-- assets/cyberweek_2026_agenda.json       # transcribed brochure programme rows
|-- assets/cyberweek_2026_speakers.json    # page 4 directory entries
`-- java/com/cyberweekcompanion/app/
    |-- MainActivity.kt                     # edge-to-edge host and destination switching
    |-- data/
    |   |-- model/AgendaModels.kt            # day, session, theme, format and filter types
    |   |-- model/NetworkingModels.kt        # local profile and v1 QR validation
    |   |-- model/ExhibitionModels.kt         # exhibitor and stamp models
    |   |-- model/OnboardingModels.kt         # persisted first-run state
    |   `-- local/                            # Room, catalog and preference repositories
    |-- feature/
    |   |-- account/                          # local profile and app preferences
    |   |-- gallery/                          # user-supplied external Google Photos day collections
    |   |-- home/                             # Home and featured programme
    |   |-- agenda/                           # programme, My Agenda and speakers
    |   |-- networking/                       # profile, QR and connections
    |   |-- navigation/                       # global Material drawer
    |   `-- onboarding/                       # welcome, education and About
    `-- ui/
        |-- components/DesignComponents.kt
        |-- navigation/AppNavigation.kt       # Home, Agenda, Questions, Social and Gallery
        `-- theme/                             # shared Inter and design tokens
```

The original PDF and the user-supplied transcription and extraction note are retained under `docs/source/` as reference material. The app consumes the structured JSON asset generated from the transcription. Each row carries its brochure page number and the original attribution text.

## Navigation and screen responsibilities

`MainActivity` remains the launcher. The bottom navigation provides Home, Agenda, Questions, Social, and Chat in that order. Gallery remains one route available from the global drawer and opens the supplied four day-grouped Google Photos collection links externally. Questions is the single event FAQ and information experience. Agenda renders `AgendaScreen`; Social opens `NetworkingScreen`; Chat opens the local unavailable-state screen. My Agenda is a filter/view within Agenda and saved sessions are opened from session details.

`MainActivity` evaluates first-launch state before rendering the app shell. `OnboardingRepository` stores onboarding, optional profile/notification education, and first-use guidance flags in app-private SharedPreferences; it does not add Room tables. A fresh installation sees the branded welcome; feature guidance appears inline on first visits and can be dismissed per feature. Package first-install/update timestamps identify an existing installation upgrade and mark the introduction skipped instead of interrupting a returning user. Account can replay the introduction without resetting other data. Optional profile setup reuses the single Networking Room profile and existing editor.

The current event identity shown in Home, onboarding, About and Questions uses the supplied dates October 26–29, 2027 and the exact theme wording `ROI`. The checked-in brochure and agenda assets contain October 2026 dates and other published programme themes. Agenda sessions and source dates are preserved as transcribed; the Agenda screen identifies that available rows come from the 2026 brochure and that no 2027 programme has been supplied. The brochure remains unchanged as source evidence.

The existing app shell is wrapped in a Material 3 `ModalNavigationDrawer` and a shared top bar with a labeled hamburger on each primary destination. Nested Home destinations and the speaker directory expose a labeled back arrow; internal feature return controls include a visible left arrow. The drawer identity header uses a raised, rounded theme surface. Menu selections reuse existing screen/destination state: Account/Settings, Notifications, speaker directory, partners, exhibition, Social/Networking, Questions and About. The live unread badge observes the existing notification repository. The drawer closes before destination changes and Material drawer Back handling closes it before leaving the current destination.

First-run onboarding uses the user-supplied `splash screen.jpg` drawable behind the existing logo and a full-width Get Started action. Gallery's day labels and URLs are stored together in `feature/gallery/GalleryScreen.kt`; Android `ACTION_VIEW` hands links to Google Photos or another compatible handler. The app does not embed collection data or show invented thumbnails.

`AgendaScreen` owns the screen state for selected day, query, day-theme and source-explicit format filters, saved-only view, selected session, and the nested speaker-directory flow. It reads the bundled programme and speaker assets and observes the local saved-session table. It does not introduce a ViewModel or repository layer for these local, static sources. Home selects the first timed Day 1 record from `AgendaProgramSource`; its featured card passes that record's ID to Agenda, which opens the matching session detail. Programme status is computed from the session date and times in the Africa/Nairobi time zone at runtime.

Search checks session titles, the brochure's speaker / format attribution field, the four published day themes, and dates. A non-empty query searches all four days unless a day filter is explicitly set. The day tabs remain four selectors; selecting a tab changes the day view. Format categories are assigned only where the printed title explicitly indicates a keynote, plenary, panel, demo, break, Q&A, or ceremony. Other rows have no assigned type.

The PDF provides twelve agenda pillars and four day-level distributions, but does not reliably map each programme row to an individual pillar. The UI therefore associates entries only with their published day theme; it does not guess per-session pillar assignments. The local speaker asset contains 47 directory names transcribed from page 4. No biographies or standalone portraits are supplied, so profiles omit biographies and use initials in place of portraits. The source transcription flags caption alignment and legibility concerns; these are detailed in `SPEAKER_SOURCE_VALIDATION.md`. Speaker-to-session references are included only when a name is explicitly present in a programme row's title or attribution. The directory is opened from Home or Agenda; it is not a bottom-navigation destination.

## Local My Agenda storage

Room stores only the fields needed to persist a user's saved-session selection and render the saved list: session ID, date, day index, time range, and title. The session ID is the primary key, and inserts use `IGNORE`, preventing duplicates. Entries are observed in date/time order. Saving a session that overlaps an already saved timed session on the same date is rejected and reported to the user; adjacent sessions are allowed. Untimed and TBC rows are not overlap-tested.

Saved selection is local to the device and persists across app restarts. The official programme asset remains immutable and separate from the user's saved list. Networking extends schema version 1 to version 2, Exhibition extends version 2 to version 3, and profile social links extend version 3 to version 4, through non-destructive migrations.

## Networking and local connections

Social hosts profile editing, personal QR, scanner, confirmation, connection search/details, and a QR-first networking landing screen. Networking reuses the existing `my-agenda.db` Room database. Schema version 2 adds `networking_profile` and `networking_connections` using the explicit 1→2 migration; the saved Agenda table is untouched. Profile deletion and connection deletion operate locally.

The v1 QR payload is a JSON object with exactly `type: "cyberweek-networking"`, integer `version: 1`, and a `profile` object. The profile may contain only `fullName`, `professionalTitle`, `organisation`, `interests`, `introduction`, `email`, and `website`. Only fields selected as public are serialized. Payload length, structure, version, keys, text types, required name, and any included URL are validated before accepting a scan. A stable SHA-256-derived ID prevents duplicate insertion. Scanner results always go through a review screen; arbitrary URLs are displayed as text and never launched.

Camera permission is requested only after tapping Start camera. CameraX provides the preview and ZXing decodes QR frames; users can paste a payload when camera access is unavailable. QR images are shared through a private cache FileProvider URI. There is no identity verification, backend, account, or cross-device synchronization. Local data and shared QR contents stay under attendee control.

The Social landing screen no longer embeds a Networking programme list. The central Agenda records and other Agenda functionality are unchanged.

## Exhibition directory and digital stamp prototype

The Exhibition Centre is a nested Home flow and does not add a bottom-navigation destination. Its exhibitor directory reads the local Room `exhibitors` table and combines category selection with text search. The supplied brochure does not identify any exhibitors or publish categories, booth numbers, dedicated exhibition locations, websites, or a floor map; therefore no exhibitor rows are seeded and the directory presents a source-based empty state. Programme speaker and partner names are not inferred to be exhibitors.

Room version 3 adds `exhibitors`, `exhibition_stamp_notes`, and `collected_exhibition_stamps`. Migration 2→3 creates these tables without changing the saved Agenda, networking profile, or connection tables. Version 4 adds a local serialized social-links field to profile and connection rows; migration 3→4 preserves existing website and privacy values. The stamp prototype stores attendee-entered labels, records manual collected/uncollected state and timestamps, and ignores duplicate stable `expo-stamp-v1-` IDs. Counts describe only the user's entered notes. They are not official contest progress, verified attendance, or prize eligibility. Stamp IDs use a separate namespace from networking connection IDs.

The brochure's Page 19 says to collect stamps from different vendors for a chance to win a laptop or tablet, but gives no vendor list, required count, validation method, timeline, or contest terms. The app documents this source limitation and does not administer or promise the prize. The Agenda's existing Day 1 exhibition break / VIP exhibition visit is linked by its original session ID.

## Design and platform behavior

Agenda uses the existing explicit light and dark Material 3 schemes, Inter typography, forest and paper palette, 20 dp card treatment, and Phosphor icons. It is scrollable and uses a four-column day selector sized to fit narrow phones. `MainActivity` still handles transparent edge-to-edge system bars. The feature adds Room and its KSP compiler integration without changing the existing Android Gradle Plugin, Kotlin, SDK, or Compose BOM versions.

## Account and personalisation

Home's menu opens Account as a nested Home flow; the five-item navigation is Home, Agenda, Questions, Social, and Chat. `AccountScreen` reads the same Room `networking_profile` row and connection records as Social and reuses the existing editor and personal QR screen. Account & Profile contains profile/networking routes; Appearance, Notifications, and preference controls live in App Settings, which is available in the global drawer. QR generation always uses the latest saved profile. The nullable Room v5 master-consent field lets legacy rows retain their exact `publicFields` set until the user changes the setting; the explicit master opt-in includes populated profile fields only. There is no separate Account profile or online profile hosting. The profile editor maps Full names, Organization name, Email, Role, and Bio to the existing fields, retains Professional interests, and stores multiple social links. QR format v2 carries approved link lists and the decoder continues to read v1 QR codes. Local appearance selection is stored by `ThemePreferenceRepository` in app-private SharedPreferences and feeds the existing `ThemeMode` Material 3 theme. Notification controls route to the existing `NotificationRepository` and `NotificationsScreen`; My Agenda links to the existing Agenda/Room records.

Account data actions are separate and confirmed. Clearing notification history leaves its preferences intact; resetting preferences returns theme to System default, disables notification preferences, and cancels tracked alarms while preserving history and user records; clearing networking data deletes only the local networking profile and connections. Questions text is memory-only and cleared when leaving that screen. No Room schema change was introduced.

## Current limits

- The schedule is a local, brochure-derived snapshot with no publishing/update mechanism.
- Some source rows are untimed or marked TBC; they are retained without inferred times.
- The source contains a day-one gap, day-three overlap, and day-four ordering/overlap issue; source validation is in `AGENDA_SOURCE_VALIDATION.md`.
- No venue/room values, separate session descriptions, verified biographies, standalone speaker portraits, or inferred per-session agenda pillars are added.
- Questions uses a local keyword matcher over verified event content and existing app catalogues. No official exhibitor inventory or exhibition map is available in the supplied source.
- Navigation remains the existing saveable destination selector rather than a back-stack navigation graph.

Account profiles are local and are not verified or synced. Firebase SDK access exists, but the app has no sign-in flow, no Firebase reads/writes, and no shared chat service. Chat says sending is not connected and displays no attendee data or message controls. Firebase Console Authentication providers and Firestore rules remain unverified; see `FIREBASE_FOUNDATION.md`.

## Onboarding, guidance and About

The first-run welcome uses the supplied CyberWeek Africa logo and verified event facts only. Onboarding state and dismissed per-feature contextual guidance persist in `OnboardingRepository` SharedPreferences. New installations must save a local Networking profile before entering the app shell; only the name is required. System Back is consumed and no skip/back control is shown during required setup. The flag is set when first-start timestamps identify a fresh install, not an upgrade. Existing stored profiles satisfy the gate; old onboarding preference values default the new flag to false, so upgrading attendees are not forced into setup. Optional profile/reminder education otherwise remains; onboarding does not request camera or notification permissions. The About screen uses PackageInfo for the app version and brochure-verified details.

## Partners and sponsors directory

Partners & Sponsors is a nested Home flow with section and quick-access entry points. `PartnerCatalogSource` loads the single immutable `cyberweek_2026_partners.json` asset once in the app host. Home shows up to three individual partner names from that catalogue without descriptions; its centered View all partners button opens the searchable/detail directory, which receives the same data. Nine organizations are explicitly listed as partners in the source (three on page 1, with two repeated on pages 16-17); all are classified only as Partner. The source does not identify a sponsor class, tiers, official website, or social links. Records carry source page references and notes where source transcription is incomplete. No Room table or migration is needed for static content; personal app data and existing Room schema remain unaffected.

## Local notifications and reminders

The global drawer opens Notifications and shows the repository's live unread count; notifications do not add a bottom destination. `NotificationRepository` stores read state, history, preferences, per-session reminder selections, and scheduled IDs as a versioned local JSON value in app-private SharedPreferences. History is limited to delivered local reminders (up to 100); no sample/live announcement is generated. Notification types include agenda reminder, announcement, networking update and general information, while announcement/networking switches are preferences only until an event source exists.

Agenda reminder settings and session selections are local. The user enables notifications in App Settings, then saves a session and enables its reminder in session details. Runtime notification permission is requested only from an enable action on Android 13+. Agenda dates/times are interpreted in `Africa/Nairobi`; missing or expired times are not scheduled. `AlarmManager.setAndAllowWhileIdle` uses stable explicit broadcast PendingIntents; boot and package-replacement receivers rebuild eligible alarms from Room's saved-session rows and local preferences. Notification channels separate high-importance agenda reminders from default-importance event information. Reminder taps open the matching Agenda detail when the session remains in the bundled programme. Room v4 adds social-link fields, and v5 adds nullable QR master-consent while preserving earlier rows.

Android may delay inexact alarms under Doze or background limits; exact-to-the-minute delivery is not promised. Reboots are reconciled when the boot receiver is allowed to run; force-stopped apps and device/vendor restrictions can delay scheduling until next launch. Permission denial or disabled system notifications prevents delivery, while the rest of the app remains usable. There is no server, FCM, live announcement feed, or cross-device sync.

## Questions and event information

Questions is the single bottom-navigation and drawer destination for event information. Its local knowledge source adapts the existing `AgendaProgramSource`, `SpeakerDirectorySource`, `PartnerCatalogSource`, and Room-backed exhibitor rows without duplicating catalogues. Supported event facts and source pages 1-2/18/19 are represented locally. The matcher normalizes phrases, recognizes supported topic/day/time intents, searches session titles and attributions, and resolves exact speaker/partner names. Responses include source labels/pages, confidence and optional actions into existing app sections. Unsupported details receive an explicit no-verified-match response.

Question and answer content lives only in Compose memory and is cleared when leaving Questions; it is not written to Room or SharedPreferences and is not sent over the network. Actions reuse existing Agenda session IDs, speaker directory/profile routes, Partners & Sponsors, Exhibition Centre and Social. This is a local event-material matcher and does not use generative AI or remote calls.

## Phase 12 implementation update

Questions remains backed by this local content matcher. Source labels/page citations and supported in-app actions are retained; unsupported questions are explicitly unavailable from current event materials. The four bottom destinations are Home, Agenda, Questions and Social. Contextual callouts on Agenda, Networking and Exhibition Centre persist per-feature dismissals in onboarding SharedPreferences. The branded welcome is the only onboarding intro page; optional profile and notification education remain. Replay changes introduction progress only. Home's speaker preview and tutorial card are removed. Agenda has a compact Filters/My Agenda/search toolbar, with expandable search, and no standalone date row or Browse speakers action. See `PHASE12_IMPLEMENTATION.md` and `PHASE12_VALIDATION.md` for historical Phase 12 scope.

## Phase 13 implementation update

The Social landing screen builds its QR from the latest observed Room profile, through `NetworkingProfile.toModel()` and `NetworkingQrPayload.encode()`. Only the approved `publicFields` and required name enter the payload; share-image and clipboard actions use the same current encoded profile. QR ink uses the shared near-black primary token on a warm-paper background. My Connections shows the local profile name and count, searchable saved details ordered newest first, connection date, initials derived from the saved name, and the existing local remove operation. No Networking programme rows are read from Agenda, and Agenda records remain in the same v3 Room schema. Light primary uses near-black ink; dark primary uses warm light ink against the dark surfaces for contrast. No migration or backend was added. See Phase 13 implementation and validation documents.

## Phase 17 implementation update

At the end of Phase 17, the bottom navigation rendered Home, Agenda, Questions, and Social. Gallery remained one route linked from the global drawer. Account & Profile used the local Room profile, consent controls, QR actions, settings, and Agenda data; Questions/help and installed package version were surfaced in the hub. The Social heading block was removed. My Connections kept newest-first local data behavior and gained a title-row search toggle. Chat Room was initially added to the drawer with a no-backend empty state. Phase 18 moved Chat into the bottom bar and refined profile and settings responsibilities. See Phase 17 and Phase 18 implementation and validation documents.

## Phase 19 implementation update

The existing transparent logo is drawn directly over the unchanged splash photo. Profile QR consent now has one master switch and nullable Room v5 migration state; legacy rows retain their old per-field approvals unless the user changes sharing. Broadening legacy partial consent requires confirmation, and only populated profile fields are encoded. The drawer includes a KICC Amphitheatre Maps search based on KICC-published venue and address details. Chat remains unavailable because Firebase sign-in, Firestore rules, and direct-message operations are not verified. Android version is 1.1.16 (code 2), shown as V1.1.16.
