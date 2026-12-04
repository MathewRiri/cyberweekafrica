# Account, Profile & Personalisation validation

## Existing data reused

- Networking profile: single `networking_profile` Room row, `NetworkingDao`, `NetworkingProfile` model and existing profile editor.
- QR: existing version 1 `NetworkingQrPayload` and personal QR image/copy workflow; it reads the current saved profile and respects the selected `publicFields`.
- Notifications: existing `NotificationRepository` and `NotificationsScreen`, including agenda reminder settings and lead time.
- My Agenda: existing Room saved-session list and Agenda destination.
- Appearance: existing `ThemeMode` and Material 3 light/dark/system implementation, now connected to persisted selection.

## Privacy and destructive actions

The Account overview names the QR-shared fields and notes private populated fields. Profile editing and networking changes use the single existing profile record. Notification history clearing, preference reset, and deleting profile plus connections are separate actions with consequence-specific confirmation. Resetting preferences cancels tracked alarms and preserves history and user data. No conversation-clear affordance is shown because assistant messages are not persisted.

## Tests and build

Focused tests cover local theme persistence and invalid-value fallback; profile edit-model conversion shared with Networking; QR use of the latest saved edit while excluding unapproved organisation, email, and introduction; notification history clearing without changing notification preferences; and the confirmation gate that prevents local-data actions from executing before confirmation.

`./gradlew.bat testDebugUnitTest assembleDebug` passed: 40 JVM tests; debug APK assembly succeeded. `git diff --check` passed. No Room schema migration was needed.

## Device verification

`adb devices` listed no connected device or emulator, so instrumentation was not run. UI rendering, system theme changes, notification permission interaction from Account, QR image sharing, and destructive confirmation dialogs remain unverified on a device.
