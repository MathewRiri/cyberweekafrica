# App architecture

## Project shape

The project remains a single Android application module using the existing `com.cyberweekcompanion.app` namespace and application ID. The app uses Kotlin, Jetpack Compose, Material 3, Kotlin DSL, and the existing Inter / warm-paper / forest-green design system. No backend, authentication, or remote event data layer is present.

```text
app/src/main/
|-- assets/cyberweek_2026_agenda.json       # transcribed brochure programme rows
|-- assets/cyberweek_2026_speakers.json    # page 4 directory entries
`-- java/com/cyberweekcompanion/app/
    |-- MainActivity.kt                     # edge-to-edge host and destination switching
    |-- data/
    |   |-- model/AgendaModels.kt            # day, session, theme, format and filter types
    |   |-- model/NetworkingModels.kt        # local networking profile and v1 QR validation
    |   |-- model/ExhibitionModels.kt        # exhibitor filtering and personal stamp IDs/progress
    |   `-- local/
|       |-- AgendaProgramSource.kt       # programme JSON reader
|       |-- SpeakerDirectorySource.kt    # speaker JSON reader
|       `-- MyAgendaStorage.kt            # Room saved-session storage
    |-- feature/
|   |-- home/                            # Home and featured programme entry
|   |-- agenda/AgendaScreen.kt           # day browsing, search, filters and details
|   |-- speakers/SpeakerDirectoryScreen.kt # directory and profile view
|   |-- networking/                         # Social destination, profiles, QR and connections
|   `-- exhibition/                         # Home-linked exhibitor directory and stamp prototype
    `-- ui/
        |-- components/DesignComponents.kt
        |-- navigation/AppNavigation.kt       # exactly five destinations
        `-- theme/                             # shared Inter and design tokens
```

The original PDF and the user-supplied transcription and extraction note are retained under `docs/source/` as reference material. The app consumes the structured JSON asset generated from the transcription. Each row carries its brochure page number and the original attribution text.

## Navigation and screen responsibilities

`MainActivity` remains the launcher and keeps the existing five-item floating navigation: Home, Agenda, Assistant, Questions, and Social. Agenda renders `AgendaScreen`; Social opens `NetworkingScreen`. No sixth destination was added. My Agenda is a filter/view within Agenda and saved sessions are opened from session details.

`AgendaScreen` owns the screen state for selected day, query, day-theme and source-explicit format filters, saved-only view, selected session, and the nested speaker-directory flow. It reads the bundled programme and speaker assets and observes the local saved-session table. It does not introduce a ViewModel or repository layer for these local, static sources. Home selects the first timed Day 1 record from `AgendaProgramSource`; its featured card passes that record's ID to Agenda, which opens the matching session detail. Programme status is computed from the session date and times in the Africa/Nairobi time zone at runtime.

Search checks session titles, the brochure's speaker / format attribution field, the four published day themes, and dates. A non-empty query searches all four days unless a day filter is explicitly set. The day tabs remain four selectors; selecting a tab changes the day view. Format categories are assigned only where the printed title explicitly indicates a keynote, plenary, panel, demo, break, Q&A, or ceremony. Other rows have no assigned type.

The PDF provides twelve agenda pillars and four day-level distributions, but does not reliably map each programme row to an individual pillar. The UI therefore associates entries only with their published day theme; it does not guess per-session pillar assignments. The local speaker asset contains 47 directory names transcribed from page 4. No biographies or standalone portraits are supplied, so profiles omit biographies and use initials in place of portraits. The source transcription flags caption alignment and legibility concerns; these are detailed in `SPEAKER_SOURCE_VALIDATION.md`. Speaker-to-session references are included only when a name is explicitly present in a programme row's title or attribution. The directory is opened from Home or Agenda; it is not a bottom-navigation destination.

## Local My Agenda storage

Room stores only the fields needed to persist a user's saved-session selection and render the saved list: session ID, date, day index, time range, and title. The session ID is the primary key, and inserts use `IGNORE`, preventing duplicates. Entries are observed in date/time order. Saving a session that overlaps an already saved timed session on the same date is rejected and reported to the user; adjacent sessions are allowed. Untimed and TBC rows are not overlap-tested.

Saved selection is local to the device and persists across app restarts. The official programme asset remains immutable and separate from the user's saved list. Networking extends schema version 1 to version 2, and Exhibition extends version 2 to version 3, through non-destructive migrations.

## Networking and local connections

Social hosts profile editing, personal QR, scanner, confirmation, connection search/details, and the networking programme. Networking reuses the existing `my-agenda.db` Room database. Schema version 2 adds `networking_profile` and `networking_connections` using the explicit 1→2 migration; the saved Agenda table is untouched. Profile deletion and connection deletion operate locally.

The v1 QR payload is a JSON object with exactly `type: "cyberweek-networking"`, integer `version: 1`, and a `profile` object. The profile may contain only `fullName`, `professionalTitle`, `organisation`, `interests`, `introduction`, `email`, and `website`. Only fields selected as public are serialized. Payload length, structure, version, keys, text types, required name, and any included URL are validated before accepting a scan. A stable SHA-256-derived ID prevents duplicate insertion. Scanner results always go through a review screen; arbitrary URLs are displayed as text and never launched.

Camera permission is requested only after tapping Start camera. CameraX provides the preview and ZXing decodes QR frames; users can paste a payload when camera access is unavailable. QR images are shared through a private cache FileProvider URI. There is no identity verification, backend, account, or cross-device synchronization. Local data and shared QR contents stay under attendee control.

Networking programme rows are filtered from `AgendaProgramSource` by the published title containing “network”. The screen links those existing session IDs back to Agenda, so programme data is not duplicated or embellished.

## Exhibition directory and digital stamp prototype

The Exhibition Centre is a nested Home flow and does not add a bottom-navigation destination. Its exhibitor directory reads the local Room `exhibitors` table and combines category selection with text search. The supplied brochure does not identify any exhibitors or publish categories, booth numbers, dedicated exhibition locations, websites, or a floor map; therefore no exhibitor rows are seeded and the directory presents a source-based empty state. Programme speaker and partner names are not inferred to be exhibitors.

Room version 3 adds `exhibitors`, `exhibition_stamp_notes`, and `collected_exhibition_stamps`. Migration 2→3 creates these tables without changing the saved Agenda, networking profile, or connection tables. The stamp prototype stores attendee-entered labels, records manual collected/uncollected state and timestamps, and ignores duplicate stable `expo-stamp-v1-` IDs. Counts describe only the user's entered notes. They are not official contest progress, verified attendance, or prize eligibility. Stamp IDs use a separate namespace from networking connection IDs.

The brochure's Page 19 says to collect stamps from different vendors for a chance to win a laptop or tablet, but gives no vendor list, required count, validation method, timeline, or contest terms. The app documents this source limitation and does not administer or promise the prize. The Agenda's existing Day 1 exhibition break / VIP exhibition visit is linked by its original session ID.

## Design and platform behavior

Agenda uses the existing explicit light and dark Material 3 schemes, Inter typography, forest and paper palette, 20 dp card treatment, and Phosphor icons. It is scrollable and uses a four-column day selector sized to fit narrow phones. `MainActivity` still handles transparent edge-to-edge system bars. The feature adds Room and its KSP compiler integration without changing the existing Android Gradle Plugin, Kotlin, SDK, or Compose BOM versions.

## Current limits

- The schedule is a local, brochure-derived snapshot with no publishing/update mechanism.
- Some source rows are untimed or marked TBC; they are retained without inferred times.
- The source contains a day-one gap, day-three overlap, and day-four ordering/overlap issue; source validation is in `AGENDA_SOURCE_VALIDATION.md`.
- No venue/room values, separate session descriptions, verified biographies, standalone speaker portraits, or inferred per-session agenda pillars are added.
- Sponsors/Exhibitors, Assistant, and Questions remain unimplemented. No official exhibitor inventory or exhibition map is available in the supplied source.
- Navigation remains the existing saveable destination selector rather than a back-stack navigation graph.
