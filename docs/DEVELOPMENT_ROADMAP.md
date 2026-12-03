# Development roadmap

This roadmap is based on the repository inspected on 3 December 2026. It identifies work to decide or do next; it does not imply that any listed app capability already exists. No event details are supplied here because none were present in the inspected project.

## Current status

- **Foundation:** one Android app module builds around an AndroidX Activity and Jetpack Compose.
- **Visible UI:** starter “Hello Android!” content in a Material 3 scaffold.
- **Navigation and product features:** none found.
- **Data/backend:** none found.
- **Tests:** generated local arithmetic sample and application package instrumentation sample only.
- **Documentation:** project overview, architecture snapshot, and this roadmap have now been added under `docs/`.

## Recommended next steps

1. **Confirm product scope and trusted content.** Agree on intended audience, core tasks, required screens, and authoritative CyberWeek Africa event information before writing feature UI or event copy. Do not fill gaps with invented dates, venues, speakers, or schedules.
2. **Define a first end-to-end flow.** Map a small, reviewable user journey and its empty/loading/error states. Decide whether it needs one screen or multiple screens before adding navigation.
3. **Prepare the design system.** Establish approved brand colors, typography, spacing, iconography, and accessibility expectations with the product/design owner. Current colors and launcher art are starter assets.
4. **Implement the first real screen and interaction.** Move screen UI out of `MainActivity.kt` when useful and add focused composables/state for the agreed flow. Keep the existing entry point and Compose setup until a concrete need requires a change.
5. **Choose data handling from requirements.** Determine source of truth, freshness, offline needs, and whether local storage or a backend is necessary. Add only the dependencies and layers needed by those choices.
6. **Replace sample tests with behavior checks.** Add UI or unit coverage for the real flow and its important states; keep test scope aligned with implemented behavior.
7. **Revisit build configuration deliberately.** Verify the configured AGP/Gradle/JDK/SDK toolchain in CI or a machine with the required SDKs. Review release optimization and keep rules when release packaging becomes a delivery goal. Do not upgrade versions without a compatibility reason.
8. **Maintain project documentation.** Update architecture and setup notes when actual modules, features, data flows, or build requirements change.

## Inspection issues to track

- The wrapper build could not be completed in this inspection environment because the Gradle 9.6.0 distribution was not locally available and the sandbox denied the network connection. This is an environment limitation, not a confirmed project build failure.
- Configured toolchain versions are recent; confirm that Android Studio/CI has a compatible JDK and Android SDK platform 37 installed.
- `androidx.lifecycle:lifecycle-runtime-ktx` is directly declared but no direct use appears in the current Kotlin source. Review it when dependencies are next maintained; do not remove it without checking generated/runtime needs and build behavior.
- Several XML color resources and commented theme examples appear to be starter leftovers. No deletion is recommended as part of this inspection.
- `rules.keep` and release optimization are configured, but their necessity and impact have not been validated by a release build.
