package com.cyberweekcompanion.app.data.local

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.cyberweekcompanion.app.MainActivity
import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.LocalNotification
import com.cyberweekcompanion.app.data.model.NotificationType
import com.cyberweekcompanion.app.data.model.reminderTriggerMillis
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.cyberweekcompanion.app.data.model.desiredReminderSessionIds

object LocalReminderScheduler {
    const val EXTRA_SESSION_ID = "notification_session_id"
    const val EXTRA_SESSION_TITLE = "notification_session_title"
    private const val CHANNEL_REMINDERS = "agenda_reminders_v1"
    private const val CHANNEL_UPDATES = "event_updates_v1"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_REMINDERS, "Agenda reminders", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Local reminders for sessions saved to My Agenda."
        })
        manager.createNotificationChannel(NotificationChannel(CHANNEL_UPDATES, "Event information", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Local event announcements and information."
        })
    }

    fun schedule(context: Context, session: AgendaSession, minutes: Int, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val triggerAt = reminderTriggerMillis(session.date.toString(), session.start?.toString(), minutes, nowMillis) ?: return false
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        val intent = Intent(context, ReminderDeliveryReceiver::class.java).apply {
            action = "com.cyberweekcompanion.app.AGENDA_REMINDER.${session.id}"
            putExtra(EXTRA_SESSION_ID, session.id)
            putExtra(EXTRA_SESSION_TITLE, session.title)
        }
        val pending = PendingIntent.getBroadcast(context, requestCode(session.id), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        return true
    }

    fun cancel(context: Context, sessionId: String) {
        val intent = Intent(context, ReminderDeliveryReceiver::class.java).apply { action = "com.cyberweekcompanion.app.AGENDA_REMINDER.$sessionId" }
        PendingIntent.getBroadcast(context, requestCode(sessionId), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)?.let { pending ->
            context.getSystemService(AlarmManager::class.java)?.cancel(pending)
            pending.cancel()
        }
    }

    suspend fun reconcile(context: Context) {
        val appContext = context.applicationContext
        val repository = NotificationRepository.get(appContext)
        val settings = repository.state.value.settings
        val sessions = MyAgendaDatabase.get(appContext).savedSessions().getAll()
        val programme = AgendaProgramSource.load(appContext).associateBy { it.id }
        val canNotify = (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(appContext).areNotificationsEnabled()
        val desiredIds = if (canNotify) desiredReminderSessionIds(settings, sessions.map { it.sessionId }.toSet()) else emptySet()
        settings.scheduledSessionIds.forEach { if (it !in desiredIds) cancel(appContext, it) }
        val scheduledIds = mutableSetOf<String>()
        desiredIds.forEach { id ->
            val session = programme[id] ?: return@forEach
            if (schedule(appContext, session, settings.reminderMinutes)) scheduledIds += id else cancel(appContext, id)
        }
        repository.updateSettings { it.copy(scheduledSessionIds = scheduledIds, reminderSessionIds = it.reminderSessionIds.intersect(sessions.map { row -> row.sessionId }.toSet())) }
    }

    private fun requestCode(id: String) = (id.hashCode() and 0x7fffffff)

    internal fun showReminder(context: Context, sessionId: String, title: String) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        val tap = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_SESSION_ID, sessionId)
        }
        val content = PendingIntent.getActivity(context, requestCode("tap-$sessionId"), tap, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val now = System.currentTimeMillis()
        val formatted = runCatching {
            val session = AgendaProgramSource.load(context).firstOrNull { it.id == sessionId }
            session?.let { "${it.date.dayOfMonth} ${it.date.month.name.lowercase().replaceFirstChar(Char::uppercase)} · ${it.start}" }
        }.getOrNull().orEmpty()
        val notificationId = requestCode("delivered-$sessionId")
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("My Agenda: $title")
            .setContentText(listOf(formatted, "Reminder for a session saved in your agenda.").filter { it.isNotBlank() }.joinToString(" · "))
            .setContentIntent(content)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        val posted = runCatching { NotificationManagerCompat.from(context).notify(notificationId, notification); true }.getOrDefault(false)
        if (posted) NotificationRepository.get(context).addNotification(
            LocalNotification("agenda-$sessionId", NotificationType.AGENDA_REMINDER, "My Agenda: $title", "Reminder for a session saved in your agenda.", now, sessionId)
        )
    }
}

class ReminderDeliveryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(LocalReminderScheduler.EXTRA_SESSION_ID) ?: return
        val title = intent.getStringExtra(LocalReminderScheduler.EXTRA_SESSION_TITLE) ?: return
        LocalReminderScheduler.showReminder(context, id, title)
    }
}

class NotificationBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != "android.intent.action.MY_PACKAGE_REPLACED") return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { LocalReminderScheduler.reconcile(context) } finally { pending.finish() }
        }
    }
}
