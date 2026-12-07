# Phase 15 — Shared surfaces, event identity and navigation

## Delivered

- Filled and tonal buttons share `CyberWeekCorners.button` (12 dp), the existing medium control radius. This consolidates the current button radius without changing it visually. Card, dialog, field and other non-button surfaces retain their established shapes.
- Home continues to feature up to three catalogue records and the existing full-directory route. Featured entries now show organisation names only; the verified catalogue remains the sole source. No descriptions, logos or links are shown on Home.
- Home, onboarding, About and Questions use the user-supplied event dates October 26–29, 2027 and the exact theme wording `ROI`. The acronym is not expanded.
- The Agenda card keeps its whole-card click behavior and accessibility semantics. The redundant “View Agenda session” CTA was removed.
- The bottom navigation fills the available width and displays each current destination name below its icon: Home, Agenda, Questions and Social. Selected icons and labels are distinct from inactive items. The bar respects navigation insets and uses full-width weighted items with 64 dp item height.

## Event source discrepancy

The checked-in brochure transcription and structured agenda describe the 2026 event (October 27–30) and different programme/day themes. The user-supplied October 26–29, 2027 dates and `ROI` theme take precedence for current event identity. The source brochure and 2026 session rows were preserved without inventing replacement session dates or times. The Agenda page labels the available rows as 2026 brochure content and states that no 2027 programme has been supplied. About and Questions do not present the old 2026 event dates or theme as current identity.

## Content sources

- Home partner names: `PartnerCatalogSource` and `app/src/main/assets/cyberweek_2026_partners.json`.
- Session titles, dates, times, day themes and attributions: existing `AgendaProgramSource` and checked-in agenda asset transcribed from `docs/source/cyberweek-africa-2026-source-content.md`.
- Current event dates and theme: supplied directly by the user for Phase 15 and centralized in `CyberWeekEventIdentity`.

No dependency changes were needed. The existing warm-paper and dark theme, Inter typography and Phosphor icon set remain in use.

## Tests and validation

Focused tests cover the shared button radius, Home partner names without descriptions, 2027 date/theme text, FAQ response wording, whole-card Agenda interactions, and bottom-navigation width, labels, selected state and navigation behavior. Final results are recorded in `PHASE15_VALIDATION.md`.

## Remaining limitations

- A verified 2027 session programme, venue confirmation and new session dates/times were not supplied. The Agenda therefore continues to show clearly attributed 2026 source rows.
- Device-level layout verification depends on an available emulator or Android device.
