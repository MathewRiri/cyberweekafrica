# Account, Profile & Personalisation

## Account entry and shared profile

The Account hub opens from the person icon in Home's existing top bar. It is a nested Home flow; the five bottom navigation destinations are unchanged. The hub observes the existing `networking_profile` Room row and writes edits through the same `NetworkingDao` and `NetworkingProfile` model used by Social. No second attendee profile copy or schema migration was added.

The existing profile editor is reused for creation and editing. Optional professional details remain optional. The Account view lists the fields approved for QR sharing and, when populated, identifies selected fields that remain private. The existing personal QR screen builds its payload from the current saved Room profile through `NetworkingQrPayload`; changes appear after save. The QR encoder continues to include only selected fields and required name, with no backend or profile hosting.

This is a local attendee profile, not an account or verified identity. The app does not request login, passwords, identity documents, or unnecessary details.

## Preferences

- Appearance offers System default, Light, and Dark. `ThemePreferenceRepository` stores the enum in the app-private `account_preferences_v1` SharedPreferences file. Invalid or absent values resolve to System default.
- Notifications opens the existing `NotificationsScreen` and its single `NotificationRepository`; reminder intervals and networking/general preferences are not duplicated.
- My Agenda is a shortcut to the existing Agenda destination and displays a count observed from the existing saved-session DAO. It does not create a second saved list.
- Networking connections are counted from the existing Room DAO.

## Local data controls

Notification history can be cleared independently of preferences, after confirmation. Reset preferences changes appearance to System default, turns notification preferences off, and cancels tracked agenda alarms; it preserves notification history, profile, connections, and saved sessions. Clear networking data deletes only the attendee profile and saved connections after an explicit confirmation. Saved Agenda rows, exhibition/stamp rows, partner catalogue assets, and official event content are not targeted. There is no clear-conversation option because Assistant turns are memory-only and disappear when leaving that feature.

## Persistence and future integration

No Room entities, version, or migrations changed. Profile and connections remain in existing Room schema v3. Notification state continues to use the existing notification preferences store. Theme choice is a small local preference. Repository boundaries keep local profile and theme storage replaceable if a future authenticated sync service is approved; this implementation has no authentication or remote synchronization.

## Verification and limits

Focused JVM tests cover theme preference reload/fallback, profile model round-trip through the shared Networking storage model, latest saved profile values in QR encoding, exclusion of private QR fields, independent notification-history clearing, and the confirmation gate for each destructive local-data action. Full test/build/device results are recorded in `ACCOUNT_PROFILE_VALIDATION.md` and the development log.

Phase 13 adds a persisted fresh-install-only requirement to save this same profile before entering the main app. It does not affect existing installations or require a migration. See `PHASE13_IMPLEMENTATION.md` for the gate, QR-first Social layout, connection refresh, and local-only behavior.
