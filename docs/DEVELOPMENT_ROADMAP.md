# Development roadmap

This roadmap reflects implementation through Phase 10, completed on 4 December 2026. It distinguishes implemented app behavior from work that still needs product or source-owner input.

## Current status

- **Project and design foundation:** single Android module, Jetpack Compose / Material 3, Inter, warm-paper / forest-green tokens, explicit light and dark themes, reusable components, and Phosphor icons.
- **Navigation:** five existing destinations (Home, Agenda, Assistant, Questions, Social) and raised Assistant control. Account, Notifications, Partners, and Exhibition are nested Home flows rather than additional destinations.
- **Home:** implemented with verified-content empty states, navigation actions, a source-backed featured Day 1 session card, and an entry to the speaker directory.
- **Agenda:** implemented using the supplied CyberWeek Africa 2026 source transcription. It has four day selectors, a chronological list, all-days search, combined day/theme/type filtering, session detail sheets, and a saved-only My Agenda view.
- **Programme content:** 74 rows from the four detailed day tables are included in the bundled local programme asset (19, 22, 23, and 10 rows by day). Day-level themes and explicit title classifications are used. Unclear speaker-directory mappings and per-session pillar relationships are not guessed.
- **My Agenda:** local Room persistence with duplicate prevention, chronological observation, removal, and same-day overlap rejection for timed entries.
- **Speakers:** 47 directory records and searchable profiles are available from Home and Agenda. Profile fields preserve extracted captions; no biographies or standalone portraits are supplied. There are 40 explicit links from directory records to programme rows, recorded only when the name occurs in the published title or attribution.
- **Networking:** Social provides locally stored profiles, field-level QR sharing consent, version 1 QR generation/scanning, confirmation before saving, searchable/removable connections, and links to existing networking-related Agenda rows. Room v2 migration preserves saved Agenda records. There is no backend or identity verification.
- **Exhibition Centre:** Home opens a searchable exhibitor directory and a local stamp-collection prototype. The source names no exhibitors, categories, booth numbers or exhibition map, so the directory is intentionally empty. The prototype records attendee-entered stamp labels and manual collected state; it does not verify attendance or administer the brochure's prize activity. Room v3 migrations preserve Agenda and networking data.
- **Partners & Sponsors:** Home section and quick access open a searchable directory and organisation details from one shared bundled catalog. Nine source-verified organisations are listed as partners; no sponsors, tiers, categories beyond Partner, or verified official links were published. No Room changes are needed.
- **Notifications:** Home's bell opens local notification history and preferences. Agenda reminders use user-selected saved sessions and configurable local alarms; read state and settings persist locally. Notifications require runtime permission on Android 13+. No live announcements/networking feed or backend exists. Exact alarm delivery and device behavior need on-device review.
- **FAQ & Event Assistant:** Assistant provides a local keyword/phrase matcher over the existing agenda, speaker, partner and exhibition records plus verified brochure facts. Answers carry source labels/pages, confidence, and in-app actions. Conversation text is memory-only. It does not use generative AI, network calls, or a backend.
- **Account & personalisation:** Home opens an Account hub backed by the existing Networking profile and QR consent fields, existing notification preference repository, existing My Agenda records, and persisted System/Light/Dark appearance selection. Local data actions have separate confirmations. There is no authentication, remote profile, or cross-device sync.
- **Reference source:** the official brochure PDF and supplied Markdown transcription and extraction note are under `docs/source/`.
- **Backend/authentication:** none.

## Recommended next steps

1. **Resolve source-review flags with the event organizer.** Confirm the missing day-one interval, day-three overlapping entries, day-four out-of-order and overlapping 11:15 rows, untimed closing activities, and ambiguous speaker attributions. Confirm page 4 speaker-caption alignment and the Divine Selase Agbeti, Peter Moehring, and Joylynn Kirui caption issues. Update validation reports and data only from a corrected/confirmed source.
2. **Confirm row-to-pillar mappings.** The brochure has a pillar matrix and day-level themes but does not map all individual sessions to a pillar. Add per-session pillar filters only after an authoritative mapping is available.
3. **Review the Agenda on devices.** Check narrow-screen density, scroll behavior, detail sheets, light/dark contrast, and touch targets on physical or emulated phones.
4. **Review saved-agenda behavior.** Confirm whether overlapping entries should be blocked or saved with a conflict warning; the current implementation blocks and reports them. Confirm whether saved entries should sync across devices in a future scope.
5. **Implement remaining features only after their content and behavior are defined.** Questions remains unimplemented. Speaker biographies, portrait assets, exhibitor listings, and exhibition map details need verified source material. Do not substitute fabricated event data.
6. **Plan programme updates.** The bundled schedule is a static snapshot. Decide how future verified programme changes should be distributed before implementing a remote source or backend.
7. **Maintain tests and release checks.** Run local unit and Compose/Android tests on the intended SDK/emulator, and verify both debug and release builds when release packaging is in scope.
