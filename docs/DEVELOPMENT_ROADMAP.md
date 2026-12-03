# Development roadmap

This roadmap reflects the inspected project on 3 December 2026. It describes next development steps; it does not claim that unfinished functionality is implemented. No CyberWeek Africa event details are included because no trusted event source was supplied in the project.

## Current status

- **Project foundation:** single Android app module using Kotlin, Jetpack Compose, and Material 3.
- **Design foundation:** explicit warm-paper/forest light and dark themes, Inter typography, shared layout tokens, Phosphor icons, reusable components, and system-default theme selection.
- **Navigation foundation:** five selectable bottom destinations (Home, Agenda, Assistant, Questions, Social) with a raised Assistant control and generic placeholders.
- **Home screen:** implemented with a forest-green hero, unpublished programme and partner states, interactive quick-access list, raised Assistant navigation, and announcements empty state.
- **Agenda, Assistant, Questions, Social screens:** not implemented; existing destinations continue to use generic placeholders.
- **Official event content:** no verified sessions or announcements are bundled.
- **Data/backend:** none; no backend or authentication has been introduced.
- **Verification:** debug build and Home instrumentation tests succeed. The PDF-inspired layout was reviewed on the API 37 emulator in light/dark modes and at simulated 360 dp and 450 dp widths. Tests cover each quick-access action and the five navigation destinations.

## Recommended next steps

1. **Review the Home screen on devices.** Check Home layout, accessibility, and light/dark rendering across small and large Android screens. Adjust screen-specific layout based on review.
2. **Confirm programme content and source.** Agree on an authoritative source and publishing status before implementing Agenda entries. Do not fill gaps with invented dates, venues, speakers, sponsors, schedules, or exhibitors.
3. **Implement the Agenda flow.** Define agenda browsing and My Agenda behavior, including empty/loading/error states. My Agenda remains accessible through relevant screens, not a sixth bottom destination.
4. **Confirm scope for remaining destinations.** Define Assistant, Questions, Social, Networking, Exhibition Centre, and Sponsors/Exhibitors behavior before replacing their temporary unavailable states.
5. **Decide data handling from requirements.** Establish source of truth, freshness, and offline needs first. Add local storage or a backend only if the approved product flow requires it.
6. **Add behavior-focused tests.** Continue replacing or supplementing template tests with checks for implemented user behavior and important state transitions.
7. **Review release configuration.** Validate release optimization and keep rules with a release build and CI before delivery. Keep dependency versions stable absent a compatibility or security reason to change them.
8. **Keep documentation current.** Update architecture and development records when implemented screens, data flows, navigation behavior, or build requirements change.
