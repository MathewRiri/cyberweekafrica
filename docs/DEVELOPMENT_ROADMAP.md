# Development roadmap

This roadmap reflects implementation through Phase 19, completed on 8 December 2026. It distinguishes implemented app behavior from work that still needs product or source-owner input.

## Current status

- **Project and design foundation:** single Android module, Jetpack Compose / Material 3, Inter, warm-paper / near-black primary ink tokens, explicit light and dark themes, reusable components, and Phosphor icons.
- **Navigation:** five bottom destinations (Home, Agenda, Questions, Social, Chat). Gallery is available from the Material 3 global side drawer alongside Account, Notifications, Speakers, Partners, Exhibition, Networking, Questions, App Settings and About. Chat explains that messaging is not connected.
- **Home:** implemented with verified-content empty states, navigation actions, and a source-backed featured Day 1 session card.
- **Agenda:** implemented using the supplied CyberWeek Africa 2026 source transcription. It has four day selectors, a chronological list, all-days search, combined day/theme/type filtering, session detail sheets, and a saved-only My Agenda view. The supplied 2027 identity details are October 26–29, 2027 and `ROI`; session rows remain dated and themed as printed in the 2026 brochure because no 2027 programme was supplied.
- **Programme content:** 74 rows from the four detailed day tables are included in the bundled local programme asset (19, 22, 23, and 10 rows by day). Day-level themes and explicit title classifications are used. Unclear speaker-directory mappings and per-session pillar relationships are not guessed.
- **My Agenda:** local Room persistence with duplicate prevention, chronological observation, removal, and same-day overlap rejection for timed entries.
- **Speakers:** 47 directory records and searchable profiles are available from Home and Agenda. Profile fields preserve extracted captions; no biographies or standalone portraits are supplied. There are 40 explicit links from directory records to programme rows, recorded only when the name occurs in the published title or attribution.
- **Networking:** Social requires a local profile before the app shell on new installs, displays the latest consent-filtered personal QR on its landing screen, and provides QR generation/scanning, confirmation before saving, searchable/newest-first/removable connections, and local-only profile editing. QR generation uses version 2, a single master sharing choice and continues to decode version 1. A nullable Room v5 field preserves legacy per-field approvals until changed. Existing upgrades bypass the first-install profile gate. No networking programme list is shown on Social; local connections are not identity-verified.
- **Exhibition Centre:** Home opens a searchable exhibitor directory and a local stamp-collection prototype. The source names no exhibitors, categories, booth numbers or exhibition map, so the directory is intentionally empty. The prototype records attendee-entered stamp labels and manual collected state; it does not verify attendance or administer the brochure's prize activity. Room v3 migrations preserve Agenda and networking data.
- **Partners & Sponsors:** Home section and quick access open a searchable directory and organisation details from one shared bundled catalog. Nine source-verified organisations are listed as partners; no sponsors, tiers, categories beyond Partner, or verified official links were published. No Room changes are needed.
- **Notifications:** The global drawer opens local notification history and preferences and shows its live unread count. Agenda reminders use user-selected saved sessions and configurable local alarms; read state and settings persist locally. Notifications require runtime permission on Android 13+. No live announcements/networking feed or backend exists. Exact alarm delivery and device behavior need on-device review.
- **Questions:** a local keyword/phrase matcher uses existing agenda, speaker, partner and exhibition records plus verified brochure facts. Answers carry source labels/pages, confidence and in-app actions. Questions are not retained after leaving the screen. No generative AI, network calls, or backend is used.
- **Account & personalisation:** Account & Profile contains saved profile, editor, QR, Networking, Agenda, Questions/help and local profile controls. Appearance, notifications, and local preference controls remain in App Settings. The profile editor stores Full names, Organization name, Email, Role, Bio, existing Professional interests, and multiple social links. A single QR sharing switch controls populated profile details, with explicit confirmation before broadening legacy partial consent. There is no authentication, remote profile, or cross-device sync.
- **Onboarding & app guidance:** Fresh installs receive a persisted branded welcome, optional profile and notification education, and dismissible feature-specific contextual guidance. Existing installations skip onboarding on upgrade; users can replay it from Account. About uses verified brochure facts and the supplied CyberWeek Africa logo. Legal/contact links were not supplied.
- **Reference source:** the official brochure PDF and supplied Markdown transcription and extraction note are under `docs/source/`.
- **Backend/authentication/messaging:** Firebase Auth and Firestore SDKs are configured as a foundation. There is no sign-in flow, active remote repository operation, or messaging service. Chat is an honest unavailable state; sending is not connected. Firebase Console providers and Firestore rules remain unverified.
- **Phase 19:** the existing transparent splash logo is displayed over the unchanged supplied photo; QR settings use one master choice with nullable legacy-consent migration and explicit confirmation before broadening saved partial consent. The drawer includes a KICC Amphitheatre Maps search based on KICC-published venue/address details. App version is V1.1.16. Chat remains unavailable pending verified Console setup and restrictive rules. See Phase 19 implementation/validation documents.

## Recommended next steps

1. **Resolve source-review flags with the event organizer.** Confirm the missing day-one interval, day-three overlapping entries, day-four out-of-order and overlapping 11:15 rows, untimed closing activities, and ambiguous speaker attributions. Confirm page 4 speaker-caption alignment and the Divine Selase Agbeti, Peter Moehring, and Joylynn Kirui caption issues. Update validation reports and data only from a corrected/confirmed source.
2. **Confirm row-to-pillar mappings.** The brochure has a pillar matrix and day-level themes but does not map all individual sessions to a pillar. Add per-session pillar filters only after an authoritative mapping is available.
3. **Review the Agenda on devices.** Check narrow-screen density, scroll behavior, detail sheets, light/dark contrast, and touch targets on physical or emulated phones.
4. **Review saved-agenda behavior.** Confirm whether overlapping entries should be blocked or saved with a conflict warning; the current implementation blocks and reports them. Confirm whether saved entries should sync across devices in a future scope.
5. **Implement remaining features only after their content and behavior are defined.** Speaker biographies, portrait assets, exhibitor listings, and exhibition map details need verified source material. Do not substitute fabricated event data.
6. **Plan programme updates.** The bundled schedule is a static snapshot. Decide how future verified programme changes should be distributed before implementing a remote source or backend.
7. **Maintain tests and release checks.** Run local unit and Compose/Android tests on the intended SDK/emulator, and verify both debug and release builds when release packaging is in scope.

## Phase 12 status

Completed: contextual feature guidance, simplified welcome, Home and Agenda refinements, and the local Questions destination. See `PHASE12_IMPLEMENTATION.md` for scope and `PHASE12_VALIDATION.md` for validation.

## Phase 13 status

Completed: fresh installs require a local profile; upgraded installs and existing profiles are not forced through setup. Social now foregrounds QR sharing and has a refreshed local connections list; its programme list is removed. Shared primary ink is near-black in light mode and warm light ink in dark mode. See `PHASE13_IMPLEMENTATION.md` and `PHASE13_VALIDATION.md`.

## Phase 14 status

Completed: Questions is the single FAQ destination; Home uses the verified partner catalogue and has clear Agenda/directory actions; Networking shows labeled QR and profile icon actions. See `PHASE14_IMPLEMENTATION.md` and `PHASE14_VALIDATION.md`.

## Phase 15 status

Completed: shared button radius token, name-only Home partner entries, user-supplied 2027 dates and `ROI` identity, removal of the redundant session CTA, and full-width labeled navigation. The brochure-derived 2026 Agenda rows remain unchanged and are called out in the app and Phase 15 docs. See `PHASE15_IMPLEMENTATION.md` and `PHASE15_VALIDATION.md`.

## Phase 16 status

Completed: supplied splash photo, shared menu/back controls, and Gallery links to the supplied day-grouped Google Photos collections. See `PHASE16_IMPLEMENTATION.md` and `PHASE16_VALIDATION.md` for the implementation and validation record. Stop for review after this phase.

## Phase 19 status

Completed: splash transparency, consent-safe master QR sharing, KICC map search, Chat availability messaging, and app version 1.1.16. Firebase remains unverified and messaging is not live. See `PHASE19_IMPLEMENTATION.md` and `PHASE19_VALIDATION.md`.
