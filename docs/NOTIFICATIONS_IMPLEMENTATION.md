# Notifications implementation

## Screens and history

Home's existing bell opens a dedicated Notifications screen and shows a badge for unread local items. The screen contains settings, chronological history, read/unread states, mark-one/read-all actions, and a detail view. Notification taps open the matching Agenda detail when the session ID still exists in the bundled programme. The five bottom navigation destinations are unchanged.

The only notification presently generated is a local reminder for a session the attendee saved and explicitly selected for reminders. No sample or live announcement is inserted. Event announcement, networking update and general information types are modeled; their preferences are stored, but no content source currently generates those types.

## Storage

`NotificationRepository` persists the notification list, read flags, settings, reminder interval, selected session IDs, and scheduled IDs as JSON in app-private SharedPreferences. History is capped at 100 records. A repository StateFlow keeps Home's unread badge and the notification list in sync. The app's Room database remains at version 3: no Room entity was required, so the migration chain and all existing saved Agenda, networking, exhibition and stamp rows remain unchanged.

## Permissions, channels, and scheduling

Android 13+ `POST_NOTIFICATIONS` permission is requested only when the user enables a notification feature. Denial leaves the app usable and keeps the setting off; the screen explains that notifications must be enabled in Android settings. On older versions, the platform runtime permission is not requested. Device notification settings are also checked at delivery.

The app creates two channels: high-importance Agenda reminders and default-importance event information. Reminder times use `AlarmManager.setAndAllowWhileIdle` with an explicit receiver PendingIntent, a stable request code, and immutable/update-current flags. This avoids exact-alarm access. Date/time parsing uses `Africa/Nairobi`; only complete future start times receive alarms. Supported lead times are 5, 10, 15, 30 and 60 minutes. A missing/invalid start or a trigger/session already in the past is skipped.

When preferences change, the scheduler reconciles desired reminders against currently saved Room sessions and cancels stale alarms. Removing a saved session cancels its alarm and selection. A boot/package-replacement receiver rebuilds alarms from saved sessions and local preferences; app launch also reconciles them. Notification taps carry only the saved session ID to the app and open its Agenda details.

## Limits

`setAndAllowWhileIdle` is inexact. Android power management, vendor rules, system notification settings, permission revocation, or force-stop behavior may delay or prevent delivery; the app does not promise minute-exact alerts. Reboot handling is implemented but not device-tested. Networking and announcement switches currently store preferences only. The app has no backend, FCM, cross-device synchronization, identity information, or server-sent messages.
