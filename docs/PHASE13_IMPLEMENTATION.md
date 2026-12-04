# Phase 13 implementation

## First-install profile gate

`OnboardingState.initialProfileRequired` is persisted in the existing onboarding SharedPreferences JSON. `evaluateFirstStartup` sets it only for a fresh install; package upgrades mark the onboarding state as an existing install and leave the requirement off. Older JSON without this field reads as `false`, so current attendees upgrading from earlier phases are not unexpectedly gated. MainActivity checks the existing Room profile before showing setup. A stored profile satisfies the gate.

After the branded welcome (Continue or Skip), a new install with no profile sees the existing `ProfileEditor`. It asks only for the user's name; the other fields and field-level `publicFields` checkboxes remain optional. Save persists through the current `NetworkingDao`; setup consumes system Back and hides the Back action. No login or identity verification is requested. The message explains that the profile is local and unverified. If a first-install user later deletes their profile, the persisted requirement gates the app again; on other installs, Networking and its QR view clearly offer profile creation before sharing.

No Room entity, schema version, migration, or user data changed. The existing profile and connection tables remain in Room v3; Agenda, notification, exhibition and stamp storage remains untouched.

## Networking and QR

The Social landing screen observes the current Room profile and converts the latest saved entity to the shared `NetworkingProfile` model. It generates the QR using the existing versioned `NetworkingQrPayload` encoder and refreshed bitmap state. That encoder includes only explicitly approved public fields (plus the required name) and keeps the existing validation/versioning. The landing screen presents scan instructions, the readable QR, saved name, share-image, copy-profile, edit-profile, QR details, and Scan to connect actions. No hosted link or public profile is created. QR modules use the near-black primary ink over warm cream; QR sharing remains a local image through the existing private FileProvider flow.

## Connections and agenda boundary

My Connections now shows the saved local profile name and connection count, supports searching saved names/titles/organisations/interests, and sorts newest-first. Cards display only stored attendee fields and connection date; initials are derived from the saved name. Detail navigation and local removal continue to use the same DAO. The UI clarifies that connections are not verified or synced. Removing one connection changes only that row.

The Social landing no longer loads or renders Networking-related Agenda rows. Agenda records, saved sessions and programme screens were not changed.

## Palette

Shared `CyberWeekPalette.Primary`, `PrimarySoft`, navigation ink, and primary tint tokens now use near-black ink in light mode. Dark mode uses warm light primary ink on dark surfaces and dark foreground content on that light primary, preserving contrast. Primary/secondary containers and tint surfaces were neutralized; warm paper, ochre and terracotta remain. QR foreground references the shared light-mode primary token. No separate website was changed.
