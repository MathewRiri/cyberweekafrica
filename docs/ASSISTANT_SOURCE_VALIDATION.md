# Assistant source validation

## Inspected sources

No standalone FAQ or existing Assistant answer engine was found; before Phase 9, Assistant was the existing bottom-navigation placeholder. The checked-in event authority is `docs/source/cyberweek-africa-2026-source-content.md` with its extraction note. The app consumes its already structured agenda (`cyberweek_2026_agenda.json`), speaker (`cyberweek_2026_speakers.json`) and partner (`cyberweek_2026_partners.json`) assets, plus the existing local Exhibition Centre data. No duplicate manually maintained agenda or speaker list was introduced.

## Supported answer groups and attribution

- Event type, dates, KICC-Nairobi venue and 2026 theme: brochure pages 1-2.
- Event purpose/overview and published delegate/hackathon figures: page 2; phrased as brochure claims rather than verified attendance results.
- Agenda dates, session titles, time text, attributions and page references: existing agenda rows from pages 7-15.
- Speaker names and available captions: existing directory from page 4; speaker biographies are not supplied.
- Partner names/descriptions and classification: the existing catalogue sourced from pages 1 and 16-17. Organisations are called partners; no distinct sponsor list or sponsorship tiers are published.
- Exhibition information: existing app directory, empty of verified exhibitor records, and the brief exhibition-stamp statement on page 19. The source does not list vendors, booths, a map, or stamp rules beyond the printed line about collecting stamps for a chance to win a laptop or tablet.
- Networking programme: existing agenda sessions whose published titles contain “network”, with their original date/time/title/page.
- Inclusion and code-of-conduct availability: page 18. The brochure says the code is shared via its website and joining instructions but does not reproduce its terms.

## Gaps and conflicts preserved

The brochure does not supply ticket prices, registration links or procedures, venue rooms/facilities/address/directions, full conduct-policy text, speaker biographies, a verified exhibitor list, booth map, or live announcements/contact routing. Requests for these details fall back instead of inferring an answer. The Day 3 overlap and Day 4 out-of-order/overlapping 11:15 rows described in `AGENDA_SOURCE_VALIDATION.md` are preserved and explicitly flagged in relevant schedule answers. Page 4 speaker-caption alignment is uncertain; the assistant uses only the app directory fields and describes them as published captions, not verified biographies. Partner source notes (including clipped descriptions/heading differences) are carried with exact partner answers.

## Verification record

Focused JVM tests cover event phrase matching, keyword/day programme search, confidence levels, source labels, session and speaker lookup, sponsor/partner distinction, exhibition gaps, unsupported questions, and a source timing conflict. `./gradlew.bat testDebugUnitTest assembleDebug` passes with 33 JVM tests and successful debug APK assembly. `git diff --check` passes.

A connected Android device was detected, but instrumentation tests did not execute: Android Test Runner could not install the app because the package was already installed (`INSTALL_FAILED_ALREADY_EXISTS`). The installed app and its data were left untouched. Device UI behavior remains unverified. No live service, user conversation storage, or generative AI is present.
