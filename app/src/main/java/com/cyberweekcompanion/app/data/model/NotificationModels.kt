package com.cyberweekcompanion.app.data.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

enum class NotificationType(val label: String) {
    ANNOUNCEMENT("Event announcement"), AGENDA_REMINDER("Agenda reminder"), NETWORKING("Networking update"), GENERAL("Event information")
}

data class LocalNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val createdAt: Long,
    val sessionId: String? = null,
    val read: Boolean = false
)

data class NotificationSettings(
    val notificationsEnabled: Boolean = false,
    val agendaRemindersEnabled: Boolean = false,
    val networkingUpdatesEnabled: Boolean = false,
    val generalAnnouncementsEnabled: Boolean = false,
    val reminderMinutes: Int = 15,
    val reminderSessionIds: Set<String> = emptySet(),
    val scheduledSessionIds: Set<String> = emptySet()
)

data class NotificationState(
    val items: List<LocalNotification> = emptyList(),
    val settings: NotificationSettings = NotificationSettings()
) {
    val unreadCount: Int get() = items.count { !it.read }
}

fun desiredReminderSessionIds(settings: NotificationSettings, savedSessionIds: Set<String>): Set<String> =
    if (settings.notificationsEnabled && settings.agendaRemindersEnabled) settings.reminderSessionIds.intersect(savedSessionIds) else emptySet()

fun LocalNotification.markAsRead() = copy(read = true)
fun List<LocalNotification>.markAllAsRead() = map { it.markAsRead() }

/** Returns a trigger only when both the reminder and the session start are still in the future. */
fun reminderTriggerMillis(
    date: String?,
    start: String?,
    intervalMinutes: Int,
    nowMillis: Long
): Long? {
    if (intervalMinutes !in setOf(5, 10, 15, 30, 60)) return null
    val sessionStart = runCatching {
        LocalDate.parse(date).atTime(LocalTime.parse(start)).atZone(ZoneId.of("Africa/Nairobi")).toInstant().toEpochMilli()
    }.getOrNull() ?: return null
    val trigger = sessionStart - intervalMinutes * 60_000L
    return trigger.takeIf { it > nowMillis && sessionStart > nowMillis }
}
