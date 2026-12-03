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
    |   `-- local/
|       |-- AgendaProgramSource.kt       # programme JSON reader
|       |-- SpeakerDirectorySource.kt    # speaker JSON reader
|       `-- MyAgendaStorage.kt            # Room saved-session storage
    |-- feature/
|   |-- home/                            # Home and featured programme entry
|   |-- agenda/AgendaScreen.kt           # day browsing, search, filters and details
|   `-- speakers/SpeakerDirectoryScreen.kt # directory and profile view
    `-- ui/
        |-- components/DesignComponents.kt
        |-- navigation/AppNavigation.kt       # exactly five destinations
        `-- theme/                             # shared Inter and design tokens
```

The original PDF and the user-supplied transcription and extraction note are retained under `docs/source/` as reference material. The app consumes the structured JSON asset generated from the transcription. Each row carries its brochure page number and the original attribution text.

## Navigation and screen responsibilities

`MainActivity` remains the launcher and keeps the existing five-item floating navigation: Home, Agenda, Assistant, Questions, and Social. Agenda now renders `AgendaScreen`; the other unfinished destinations still use the existing placeholder. No sixth destination was added. My Agenda is a filter/view within Agenda and saved sessions are opened from session details.

`AgendaScreen` owns the screen state for selected day, query, day-theme and source-explicit format filters, saved-only view, selected session, and the nested speaker-directory flow. It reads the bundled programme and speaker assets and observes the local saved-session table. It does not introduce a ViewModel or repository layer for these local, static sources. Home selects the first timed Day 1 record from `AgendaProgramSource`; its featured card passes that record's ID to Agenda, which opens the matching session detail. Programme status is computed from the session date and times in the Africa/Nairobi time zone at runtime.

Search checks session titles, the brochure's speaker / format attribution field, the four published day themes, and dates. A non-empty query searches all four days unless a day filter is explicitly set. The day tabs remain four selectors; selecting a tab changes the day view. Format categories are assigned only where the printed title explicitly indicates a keynote, plenary, panel, demo, break, Q&A, or ceremony. Other rows have no assigned type.

The PDF provides twelve agenda pillars and four day-level distributions, but does not reliably map each programme row to an individual pillar. The UI therefore associates entries only with their published day theme; it does not guess per-session pillar assignments. The local speaker asset contains 47 directory names transcribed from page 4. No biographies or standalone portraits are supplied, so profiles omit biographies and use initials in place of portraits. The source transcription flags caption alignment and legibility concerns; these are detailed in `SPEAKER_SOURCE_VALIDATION.md`. Speaker-to-session references are included only when a name is explicitly present in a programme row's title or attribution. The directory is opened from Home or Agenda; it is not a bottom-navigation destination.

## Local My Agenda storage

Room stores only the fields needed to persist a user's saved-session selection and render the saved list: session ID, date, day index, time range, and title. The session ID is the primary key, and inserts use `IGNORE`, preventing duplicates. Entries are observed in date/time order. Saving a session that overlaps an already saved timed session on the same date is rejected and reported to the user; adjacent sessions are allowed. Untimed and TBC rows are not overlap-tested.

Saved selection is local to the device and persists across app restarts. The official programme asset remains immutable and separate from the user's saved list. No migrations are needed at schema version 1; future schema changes require a Room migration.

## Design and platform behavior

Agenda uses the existing explicit light and dark Material 3 schemes, Inter typography, forest and paper palette, 20 dp card treatment, and Phosphor icons. It is scrollable and uses a four-column day selector sized to fit narrow phones. `MainActivity` still handles transparent edge-to-edge system bars. The feature adds Room and its KSP compiler integration without changing the existing Android Gradle Plugin, Kotlin, SDK, or Compose BOM versions.

## Current limits

- The schedule is a local, brochure-derived snapshot with no publishing/update mechanism.
- Some source rows are untimed or marked TBC; they are retained without inferred times.
- The source contains a day-one gap, day-three overlap, and day-four ordering/overlap issue; source validation is in `AGENDA_SOURCE_VALIDATION.md`.
- No venue/room values, separate session descriptions, verified biographies, standalone speaker portraits, or inferred per-session agenda pillars are added.
- Networking, Exhibition Centre, Sponsors/Exhibitors, Assistant, Questions, and Social features remain unimplemented.
- Navigation remains the existing saveable destination selector rather than a back-stack navigation graph.
