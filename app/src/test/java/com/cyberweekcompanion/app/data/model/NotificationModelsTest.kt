package com.cyberweekcompanion.app.data.model

import com.cyberweekcompanion.app.data.local.NotificationRepository
import com.cyberweekcompanion.app.data.local.NotificationStateStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class NotificationModelsTest {
    private class MemoryStore : NotificationStateStore {
        var value: String? = null
        override fun read() = value
        override fun write(value: String) { this.value = value }
    }

    @Test fun individualAndBulkReadStateUpdatesUnreadCount() {
        val store = MemoryStore()
        val repository = NotificationRepository(store)
        repository.addNotification(item("one"))
        repository.addNotification(item("two"))
        repository.markRead("one")
        assertEquals(1, repository.state.value.unreadCount)
        repository.markAllRead()
        assertEquals(0, repository.state.value.unreadCount)
        assertTrue(repository.state.value.items.all { it.read })
    }

    @Test fun notificationAndPreferenceStateSurvivesRepositoryReloadAndDeduplicates() {
        val store = MemoryStore()
        val first = NotificationRepository(store)
        first.updateSettings { it.copy(notificationsEnabled = true, agendaRemindersEnabled = true, reminderMinutes = 30, reminderSessionIds = setOf("session-a")) }
        first.addNotification(item("same"))
        first.addNotification(item("same"))
        val restored = NotificationRepository(store)
        assertEquals(1, restored.state.value.items.size)
        assertEquals(30, restored.state.value.settings.reminderMinutes)
        assertEquals(setOf("session-a"), restored.state.value.settings.reminderSessionIds)
    }

    @Test fun clearingHistoryKeepsNotificationPreferences() {
        val store = MemoryStore()
        val repository = NotificationRepository(store)
        repository.updateSettings { it.copy(notificationsEnabled = true, agendaRemindersEnabled = true, reminderMinutes = 30) }
        repository.addNotification(item("history"))
        repository.clearHistory()
        assertTrue(repository.state.value.items.isEmpty())
        assertTrue(repository.state.value.settings.notificationsEnabled)
        assertTrue(repository.state.value.settings.agendaRemindersEnabled)
        assertEquals(30, repository.state.value.settings.reminderMinutes)
    }

    @Test fun reminderPlanIntersectsSavedSessionsAndDisablesCleanly() {
        val active = NotificationSettings(true, true, reminderSessionIds = setOf("a", "b"))
        assertEquals(setOf("a"), desiredReminderSessionIds(active, setOf("a")))
        assertTrue(desiredReminderSessionIds(active.copy(agendaRemindersEnabled = false), setOf("a")).isEmpty())
        assertTrue(desiredReminderSessionIds(active.copy(notificationsEnabled = false), setOf("a")).isEmpty())
    }

    @Test fun reminderTimeUsesNairobiAndRejectsPastMissingOrInvalidTimes() {
        val date = LocalDate.of(2027, 10, 27)
        val start = date.atTime(10, 0).atZone(ZoneId.of("Africa/Nairobi")).toInstant().toEpochMilli()
        val now = date.atTime(9, 40).atZone(ZoneId.of("Africa/Nairobi")).toInstant().toEpochMilli()
        assertEquals(start - 15 * 60_000L, reminderTriggerMillis(date.toString(), "10:00", 15, now))
        assertNull(reminderTriggerMillis(date.toString(), null, 15, now))
        assertNull(reminderTriggerMillis("not-a-date", "10:00", 15, now))
        assertNull(reminderTriggerMillis(date.toString(), "10:00", 15, start))
        assertNull(reminderTriggerMillis(date.toString(), "10:00", 7, now))
    }

    private fun item(id: String) = LocalNotification(id, NotificationType.GENERAL, "Local update", "Test record", 1000)
}
