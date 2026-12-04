# Notifications source and behavior validation

## Inspected event source

The checked-in source transcription is `docs/source/cyberweek-africa-2026-source-content.md`; the requested `docs/source/` directory contains that transcription and an extraction note, but no separate notification policy. The programme tables publish the four event dates (27-30 October 2026) and session times. The app's existing agenda asset is the structured version used for reminders. No announcement schedule, reminder lead time, notification channel policy, or networking notification feed is published.

## Implemented content rules

The notification history starts empty and records a reminder only after Android reports that its local notification was posted. No official announcement, sponsor promotion, attendee message, or server delivery is fabricated. Reminder title and date/time come from the saved session and existing programme record. Missing or invalid dates/times and sessions whose start/reminder time has passed are not scheduled. All date/time interpretation is anchored to `Africa/Nairobi`.

The programme dates are in October 2026 and are already past as of the current implementation date (4 December 2026); therefore the supplied source currently yields no eligible future session reminders. The reminder flow is exercised through date-injected unit tests, not a claim of a current live reminder.

## Local-only and platform limits

Read state and preferences are app-private SharedPreferences JSON. Saved session eligibility is read from the existing Room v3 table. No database migration is required. Android 13+ runtime permission is requested on a feature enable action. Inexact alarms can be deferred, and actual delivery, permissions, channel behavior, reboot restoration, and notification tap navigation have not been verified on a connected device in this run.

## Phase 8 final verification

### Code inspection findings

| Check | Finding |
| --- | --- |
| Reboot restore | `RECEIVE_BOOT_COMPLETED` is declared. The manifest receiver handles `BOOT_COMPLETED` and `MY_PACKAGE_REPLACED`, calls `goAsync`, and reconciles on an IO coroutine from persisted SharedPreferences and saved Room rows. This supports restoration by inspection; it is not proof of delivery after reboot. |
| Duplicate restoration | Reconciliation uses a stable explicit broadcast PendingIntent per session. Repeating `setAndAllowWhileIdle` with the same PendingIntent replaces its alarm; it does not intentionally enqueue another identical alarm. |
| Removed/disabled sessions | Agenda removal explicitly cancels and drops the session selection. Preference changes and interval changes call reconciliation, which cancels IDs tracked as scheduled but no longer desired. **Review finding:** if a previously scheduled session ID remains selected/saved but no longer exists in the current programme asset, `programme[id] ?: return@forEach` skips scheduling without cancelling its old alarm. The final persisted scheduled-ID set then omits it, so later reconciliation may no longer know to cancel that stale alarm. This is an outstanding edge case. |
| Preference rescheduling | Master/category switches, agenda reminder changes, interval chips and per-session switches update preferences and invoke reconciliation. Permission denial leaves the pending enable change unapplied. |
| Past/invalid sessions | `reminderTriggerMillis` rejects unsupported intervals, parse failures, absent starts, triggers at/before `now`, and starts at/before `now`. A failed schedule for a present programme record is cancelled during reconciliation. The missing-programme edge case above remains. |
| Time zone | Trigger calculation uses `Africa/Nairobi`. Notification history timestamps are formatted in the same zone. Agenda event dates/times come from the existing programme/session model. |
| Permission denial | Scheduling checks Android 13+ permission and system notification enablement; delivery checks both again and catches notification-post errors. The UI only applies a setting after permission is granted and offers system notification settings guidance. This is code inspection, not a permission-dialog test. |
| Tap target | The notification content PendingIntent explicitly targets `MainActivity` and carries the session ID. `onCreate` and `onNewIntent` pass that ID into Agenda navigation; a tap for an ID no longer in the programme falls back to Agenda without a matching detail. |
| History/read persistence | The repository serializes items and read flags to app-private SharedPreferences JSON and reloads them on construction. Unit tests verify serialize/reload behavior with an in-memory store; the Android SharedPreferences adapter and process-restart behavior were not device-tested. |
| Unread badge | The Home badge reads the repository StateFlow's unread count. Individual and bulk actions update that same flow; unit tests cover both state transitions. UI badge behavior was not device-tested. |
| IDs and collision check | Request codes and notification IDs are deterministic masked Java string hashes. PendingIntent identity also includes the explicit action containing the full session ID. A check of all 74 current agenda IDs found no notification-ID collisions. The notification manager still accepts only an integer ID, so a theoretical 31-bit hash collision is possible for a future identifier set. |
| API/flags | The app minSdk is 24. `setAndAllowWhileIdle` and immutable PendingIntent flags are available at that minimum; notification channels are guarded at API 26 and `POST_NOTIFICATIONS` checks are guarded at API 33. PendingIntents use `FLAG_IMMUTABLE` with `FLAG_UPDATE_CURRENT` for delivery/taps and `FLAG_NO_CREATE` for cancellation. |

### Commands and device checks

- `./gradlew.bat testDebugUnitTest assembleDebug`: passed; all 21 JVM tests passed and the debug APK assembled.
- `git diff --check`: passed.
- `adb devices` listed a device during this final review, but no instrumentation or notification workflow was run on it. In particular, reboot restoration, actual OS notification delivery, permission grant/denial UI, alarm cancellation/rescheduling, tap-through, and process-restart persistence remain unverified on-device.
- The supplied October 2026 programme is already in the past for this review. Future-time behavior is covered by unit tests with a supplied test clock; a real notification from the supplied agenda was not demonstrated.

Code inspection confirms the implementation paths described above, subject to the stale-alarm case and theoretical hash collision. It does not establish actual Android delivery or reboot behavior.
