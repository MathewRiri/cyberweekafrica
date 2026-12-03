# Development roadmap

This roadmap reflects the inspected project on 3 December 2026. It describes next development steps; it does not claim that unfinished functionality is implemented. No CyberWeek Africa event details are included because no trusted event source was supplied in the project.

## Current status

- **Project foundation:** single Android app module using Kotlin, Jetpack Compose, and Material 3.
- **Design foundation:** explicit light/dark lavender and purple themes, Manrope typography, shared layout tokens, reusable components, and system-default theme selection.
- **Navigation foundation:** five selectable bottom destinations (Home, Agenda, Assistant, Questions, Social) with a raised Assistant control and generic placeholders.
- **Feature screens and event content:** not implemented.
- **Data/backend:** none; no backend or authentication has been introduced.
- **Verification:** `./gradlew.bat assembleDebug` succeeds. Device visual checks have not been performed.

## Recommended next steps

1. **Confirm product scope and trusted content.** Agree on intended audience, core tasks, required screens, and authoritative CyberWeek Africa information before adding screen content. Do not fill gaps with invented dates, venues, speakers, sponsors, schedules, or exhibitors.
2. **Define the first user flow.** Map the smallest useful journey and its loading, empty, and error states. Decide what navigation/back behavior it needs before adopting a navigation library.
3. **Review the design foundation on devices.** Inspect light and dark rendering, accessibility, and small/large Android layouts on emulator or hardware. Adjust tokens and components based on concrete review.
4. **Implement only the agreed screen flow.** Add screen-specific UI and state while preserving the single app module and existing package. Keep My Agenda accessible through relevant screens; it is not a sixth bottom destination.
5. **Decide data handling from requirements.** Establish source of truth, freshness, and offline needs first. Add local storage or a backend only if the approved product flow requires it.
6. **Add behavior-focused tests.** Replace or supplement template tests with checks for actual implemented user behavior and important state transitions.
7. **Review release configuration.** Validate release optimization and keep rules with a release build and CI before delivery. Keep dependency versions stable absent a compatibility or security reason to change them.
8. **Keep documentation current.** Update architecture and development records when implemented screens, data flows, navigation behavior, or build requirements change.
