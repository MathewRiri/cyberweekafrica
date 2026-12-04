# Phase 6 — Exhibition Centre and digital stamp collection

## Navigation and screens

The Home quick-access “Exhibition Centre” row opens a nested flow while keeping the existing five bottom-navigation destinations. The flow contains an exhibition overview, searchable exhibitor directory, exhibitor detail view, personal stamp journey, and stamp detail/history. Existing programme exhibition rows link to their original Agenda details.

## Exhibitor directory

Room exposes an exhibitor table and the UI supports case-insensitive search across organisation, description, category, booth number, and location. Category chips are derived only from imported exhibitor records and combine with search. At implementation, there are **zero verified exhibitor records and zero categories**, so the directory presents an explanatory empty state. No fake logos, companies, categories, booth numbers, web links, or floor map are created. See `EXHIBITION_SOURCE_VALIDATION.md`.

## Stamp collection prototype

The supplied source confirms an exhibition stamp activity, but does not explain its operating rules. The app labels its journey as a **personal prototype**. A user may add a personal note label, inspect it, mark it collected or uncollected, and remove it. The app shows collected/uncollected states, a timestamped local history, and progress over the user's own entered stamp-note inventory. Duplicate normalized labels map to a stable `expo-stamp-v1-` identifier and Room insert-ignore prevents duplicates.

These records do not prove attendance, identify or verify a vendor, count against an official target, qualify someone for a prize, or redeem anything. The source's Page 19 mentions a chance to win a laptop or tablet, but the app does not track or promise that prize because its rules are absent. No networking QR payloads are reused; the manual stamp namespace is separate.

## Storage and migration

Room schema version 3 adds `ExhibitorEntity`, `ExhibitionStampEntity`, and `CollectedStampEntity`. The 2→3 migration creates the exhibition tables without deleting or rewriting saved Agenda sessions, the networking profile, saved connections, or prior tables. Exhibitor records can be populated later from a verified source. Stamp notes and collection timestamps remain on-device.

## Source limitations

The requested `docs/source/cyberweek-africa-2026.md` filename is absent from this checkout; implementation uses the supplied `docs/source/cyberweek-africa-2026-source-content.md` transcription and existing Agenda asset. No exhibitor names, categories, booth assignments, individual exhibition locations, websites, map, vendor stamp codes, collection target, verification method, or contest rules were present. The only directly identified exhibition moments in the Agenda are reused as links, not copied into a new schedule.
