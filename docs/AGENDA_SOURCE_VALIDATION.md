# Agenda source validation

## Source used

The application data was transcribed from the user-supplied `cyberweek-africa-2026-source-content.md`, with the accompanying `cyberweek-africa-2026-extraction-note.md`. Both are retained beside the original 20-page brochure at `docs/source/`. The extraction note states that agenda pages 7–8, 10–11, and 13–15 were rendered and checked during transcription. The app data retains the source page per row and preserves the brochure's schedule wording and printed order in the bundled JSON asset.

The source transcription was read in full for this implementation. I did not independently reopen and compare every row against the page images during this code pass. Therefore, the figures below count rows transcribed from the supplied agenda tables; they should not be read as organizer-approved corrections or as independent PDF-image verification.

## Included agenda rows

| Day | Date | Source pages | Transcribed rows |
|---|---|---:|---:|
| Tuesday | 27 October 2026 | 7–8 | 19 |
| Wednesday | 28 October 2026 | 10–11 | 22 |
| Thursday | 29 October 2026 | 13–14 | 23 |
| Friday | 30 October 2026 | 15 | 10 |
| **Total** |  |  | **74** |

Counts include table rows with blank or TBC time fields (such as guest-of-honor and closing activity rows) when they contain a programme label. Empty table rows and the separate day-theme lines are not counted. The original time string is retained; parsed start/end values are used only when the range is in a clear `HH:mm–HH:mm` form. The visible agenda sorts timed rows by start time and places untimed rows after them.

## Items needing organizer review

1. **Tuesday, page 8:** after the 14:10–14:30 entry, the next timed row begins at 15:20. The extraction note identifies the 14:30–15:20 interval as unexplained. No row was invented to fill it.
2. **Wednesday, page 10:** the 12:45–13:00 entry is followed by lunch at 13:10, leaving an apparent ten-minute gap in the printed times. It is retained as printed.
3. **Thursday, page 13:** the 10:20–11:00 plenary overlaps the separate 10:40–11:00 Networking Break row. The overlap is retained. The visible list orders the entries by start time.
4. **Friday, page 15:** the 11:15–11:45 humanitarian food-security row is printed before the 10:55–11:15 policy row, and it overlaps the 11:15–11:35 conference-report row. Both printed times and entries are preserved; the UI sorts by time.
5. **Untimed entries:** several guest-of-honor / closing rows have no published time. They remain untimed; no duration or ordering is inferred for them beyond appearing after timed entries in the sorted view.
6. **Speaker directory, page 4:** the extraction note says portrait-to-caption alignment is ambiguous. The Agenda displays the timetable's source attribution field verbatim. It does not infer individual person/role associations from the directory.
7. **Descriptions and venue:** no separate room/venue field is present in the supplied agenda tables, and the extraction note flags incomplete brochure descriptions. No descriptions or venues were invented.
8. **Pillar assignment:** the brochure gives twelve agenda pillars and four day-level distributions, but not a confident mapping from every session to one pillar. The app uses the four day-level themes and does not assign individual session pillars by inference.

## Classification rules used

Session format is tagged only when the printed title explicitly includes a recognizable label: keynote, plenary, panel, demo, break, Q&A, or opening/closing/award activity. Remaining rows are shown with a neutral “Programme” label and no format filter classification. The per-day theme comes from the brochure's four-day distribution on page 6; it is not represented as a session-level pillar confirmation.

## Future validation

Please ask the event organizer to confirm the timing/overlap items above and provide a definitive session-to-pillar and speaker-to-session mapping. When confirmed material is supplied, update the JSON asset and this report together while retaining the corresponding source page. Do not silently alter these transcribed rows.
