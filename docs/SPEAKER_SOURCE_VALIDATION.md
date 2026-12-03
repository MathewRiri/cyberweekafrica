# Speaker source validation

## Source and import

The directory data was taken from the supplied transcription `docs/source/cyberweek-africa-2026-source-content.md`, Page 4 (speaker directory), with its accompanying extraction note. It contains **47 names**. The note explicitly says the speaker-to-caption mapping on page 4 should be confirmed with the source owner. This implementation pass used the supplied transcription; it did not independently render the PDF page image, so uncertain caption alignment remains unresolved.

The app asset is `app/src/main/assets/cyberweek_2026_speakers.json`. It contains one profile record for each of the 47 names. There are no verified biographies in the supplied directory and no standalone portrait assets in the project. Profiles therefore omit biography text and use initials for the portrait area. The brochure's small page-grid portraits were not cropped into individual images.

The source transcription presents published name and caption text. Where a caption could be separated into professional title and organisation without changing its wording, the structured fields retain the source wording and the original caption is also kept as `sourceCaption`. When parsing would require guessing, fields are left empty and the caption is displayed as supplied.

## Caption and alignment review flags

- **Dr. Divine Selase Agbeti** — the supplied extraction labels the caption partly garbled and only preserves the fragment “Director … Cyber Security Network – Ghana.” No title or organisation was imported from that fragment.
- **Peter Moehring** — the supplied extraction gives “Managing Director at Munich” and explicitly marks the caption unclear. It is kept as a single source caption; title and organisation are not split.
- **Joylynn Kirui** — no caption is legible in the supplied extraction. The profile contains the name only.
- **All page 4 entries** — the extraction note warns that portrait/caption alignment needs source-owner confirmation. For other entries the extracted captions are preserved, but their association to the pictured person remains subject to that warning.
- **Portraits** — availability is limited to the brochure grid. No individual portrait reference is asserted in app data.

These flags should be resolved against a source-owner-confirmed directory before enriching profile details or adding portraits.

## Programme relationships

The bundled data has **40 speaker-to-session references** spanning **26 unique programme rows**. A relationship is included only where the speaker's name is explicitly present in the published agenda row's title or attribution. Directory membership alone is not used to create links. Each stored session ID was checked against the 74-row programme asset; no dangling IDs were found. These references identify textual programme mentions and do not add biographies, roles, or other claims.

The Home featured programme is selected from the central agenda asset as the earliest timed Day 1 record. It resolves to session ID `p7-22` (Arrival, Registration & Executive Networking, Tuesday 27 October 2026, 08:00–08:45, Secretariat). The Home card passes that same ID into Agenda's existing session detail flow. Its status is derived from the session date and time using Africa/Nairobi local time; it is not a fixed “upcoming” label.
