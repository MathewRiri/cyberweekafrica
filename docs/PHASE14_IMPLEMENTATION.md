# Phase 14 — App content and interface refinements

## Delivered

- Removed the standalone Assistant screen and its bottom-navigation destination. Questions remains the single event FAQ and information experience, retains the checked-content matcher, source attribution and existing links into Agenda, Speakers, Partners, Exhibition and Networking. The drawer's FAQ entry and Account copy now lead/name Questions. The local matcher is described as event-material answers; it is not presented as AI.
- Updated Networking's landing card to show four Phosphor icon actions with visible labels and matching accessibility names: Share QR, Copy profile, Edit profile and QR details. They reuse the existing QR generator, share intent, clipboard encoding, profile editor and details page. The QR still derives from the latest Room profile and `publicFields` consent settings.
- Home shows up to three individual partner entries from `PartnerCatalogSource`; names, classifications and any descriptions come from the existing checked catalogue. The centered View all partners button opens the existing directory. Empty and load-error states do not add filler records.
- Added a centered Home View Agenda button to the existing Agenda destination. Quick access now routes Networking and Partners & Sponsors to their existing features and uses the correct directory label.
- Retained the warm-paper theme, bundled Inter typography and existing Phosphor dependency. No Google Fonts or icon dependency upgrade was needed.

## Content sources and gaps

- Event facts and agenda answers use the checked-in brochure transcription under `docs/source/` and the existing bundled agenda, speaker and partner assets.
- Home partners use `app/src/main/assets/cyberweek_2026_partners.json` as the sole source. It contains nine source-verified organisations classified as Partner; no sponsor classifications or official links are provided. The first three catalogue records appear on Home. Existing transcription caveats and incomplete descriptions remain documented in `PARTNERS_SPONSORS_SOURCE_VALIDATION.md`.
- No announcements feed, live update service, sponsor records or official partner URLs are available. Announcements remain an explicit empty state; no sample data was added.
- No QR payload or identity details are fabricated. Name remains included by the existing QR consent model; optional fields follow the saved public-field selection.

## Tests and verification

- Added unit coverage for the Home partner selection cap and empty/error sources.
- Updated Compose tests for the four remaining navigation destinations, Questions selection, centered Home Agenda and View all partners actions, and functional quick access routes.
- Build and validation results are recorded in `PHASE14_VALIDATION.md`.

## Remaining limitations

- Networking controls and screen layout are covered by the existing code paths, but device/emulator instrumentation availability determines whether those taps can be visually verified.
- FAQ answers remain a local keyword/phrase matcher over checked-in sources. Unsupported details correctly remain unavailable; no generative model or remote update service exists.
