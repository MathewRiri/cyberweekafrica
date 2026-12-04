# Phase 12 implementation

## Guidance and onboarding

The branded first launch screen remains the introduction entry point. Continue completes it directly and Skip still records a skip. The six feature explanation pages are removed. Optional local profile setup and reminder education remain separate and continue to reuse the existing profile and notification flows; onboarding does not request camera or notification permissions.

`OnboardingState.dismissedGuidance` stores a set of feature keys in the existing versioned SharedPreferences JSON value. `OnboardingRepository.dismissGuidance` persists each dismissal, and `ContextualGuidance` reads the state and renders a compact, inline, dismissible card. Guidance is currently available on Agenda, Social/Networking, Exhibition Centre and Assistant. Replaying the introduction only changes completion/skip flags; it does not touch user data or dismissed feature help.

## Home and Agenda

Home no longer renders the Speakers preview/heading or the “A quick way around” first-use card. The Home-only speaker callback and old guidance display logic were removed. Other Home sections and actions remain.

Agenda no longer shows the standalone event date below its description or the “Browse speakers” action. Session dates/times and the speaker directory reached through the app menu remain. Filters, My Agenda and an accessible search icon share a compact toolbar row. Search opens inline and can be collapsed; the query and existing filter behavior remain intact when expanded. Clearing text remains available in the search field.

## Questions and shared answers

Questions is now a browsable list of common event questions plus a custom question field. Every answer is produced by the existing `AssistantRepository` / `AssistantMatcher` using `AssistantKnowledgeSource`, which adapts the agenda, speaker and partner catalogues and Room exhibitor rows. Source labels and brochure page references are displayed with answers, and the repository's existing in-app actions remain available. Unknown questions receive the cautious “unavailable from the event materials” response. Questions are evaluated locally; no request is sent to organisers or a service.

The bottom bar remains exactly Home, Agenda, Assistant, Questions and Social.

## Data and limits

No Room schema, event catalogue or permission behavior changed. Existing onboarding JSON remains readable because the new guidance set has an empty default. Existing saved sessions, profiles, connections, notification state/history, theme, stamps and event records are not changed by replay. FAQ coverage is limited to intents the current Assistant matcher supports, and event answers remain limited to bundled verified material.
