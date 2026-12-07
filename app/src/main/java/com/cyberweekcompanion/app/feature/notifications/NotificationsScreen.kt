package com.cyberweekcompanion.app.feature.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.Bell
import com.cyberweekcompanion.app.data.local.LocalReminderScheduler
import com.cyberweekcompanion.app.data.local.NotificationRepository
import com.cyberweekcompanion.app.data.model.LocalNotification
import com.cyberweekcompanion.app.data.model.NotificationType
import com.cyberweekcompanion.app.ui.components.EmptyState
import com.cyberweekcompanion.app.ui.components.EventCard
import com.cyberweekcompanion.app.ui.components.FilterChip
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun NotificationsScreen(repository: NotificationRepository, onClose: () -> Unit, onOpenSession: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by repository.state.collectAsState()
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<LocalNotification?>(null) }
    var permissionHelp by remember { mutableStateOf(false) }
    var pendingPermissionChange by remember { mutableStateOf<((com.cyberweekcompanion.app.data.model.NotificationSettings) -> com.cyberweekcompanion.app.data.model.NotificationSettings)?>(null) }
    var permissionGranted by remember {
        mutableStateOf(
            (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
                NotificationManagerCompat.from(context).areNotificationsEnabled()
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        permissionHelp = !granted
        if (granted) pendingPermissionChange?.let { change ->
            repository.updateSettings(change)
            scope.launch(Dispatchers.IO) { LocalReminderScheduler.reconcile(context) }
        }
        pendingPermissionChange = null
    }

    fun enablePreference(change: (com.cyberweekcompanion.app.data.model.NotificationSettings) -> com.cyberweekcompanion.app.data.model.NotificationSettings) {
        val needsPermission = Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        val next = change(state.settings)
        val isEnablingFeature = (!state.settings.notificationsEnabled && next.notificationsEnabled) ||
            (!state.settings.agendaRemindersEnabled && next.agendaRemindersEnabled) ||
            (!state.settings.networkingUpdatesEnabled && next.networkingUpdatesEnabled) ||
            (!state.settings.generalAnnouncementsEnabled && next.generalAnnouncementsEnabled)
        val needsEnabledPermission = next.notificationsEnabled && isEnablingFeature
        if (needsPermission && needsEnabledPermission) {
            pendingPermissionChange = change
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        else {
            repository.updateSettings { next }
            permissionGranted = true
            scope.launch(Dispatchers.IO) { LocalReminderScheduler.reconcile(context) }
        }
    }

    if (selected != null) {
        val item = selected!!
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            TextButton(onClick = { selected = null }) { Text("←  Back to notifications") }
            Text(item.type.label.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(item.title, style = MaterialTheme.typography.headlineMedium)
            Text(formatTime(item.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(item.message, style = MaterialTheme.typography.bodyLarge)
            item.sessionId?.let { id -> Button(onClick = { onOpenSession(id) }, shape = RoundedCornerShape(CyberWeekCorners.button.dp)) { Text("Open saved session") } }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onClose, modifier = Modifier.align(Alignment.Start)) { Text("←  Back to Home") }
            Text("Notifications", style = MaterialTheme.typography.headlineMedium)
            Text("Local reminders and updates for your event companion.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Notification settings", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            PreferenceRow("Local notifications", "Allow this device to show event companion alerts.", state.settings.notificationsEnabled, { checked ->
                enablePreference { it.copy(notificationsEnabled = checked, agendaRemindersEnabled = if (checked) it.agendaRemindersEnabled else false) }
            })
            PreferenceRow("My Agenda reminders", "Schedule reminders for sessions you save and select.", state.settings.agendaRemindersEnabled, { checked ->
                enablePreference { it.copy(notificationsEnabled = true, agendaRemindersEnabled = checked) }
            }, enabled = state.settings.notificationsEnabled)
            Text("Remind me", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(5, 10, 15, 30, 60).forEach { minutes ->
                    FilterChip("${minutes}m", state.settings.reminderMinutes == minutes, {
                        repository.updateSettings { it.copy(reminderMinutes = minutes) }
                        scope.launch(Dispatchers.IO) { LocalReminderScheduler.reconcile(context) }
                    })
                }
            }
            PreferenceRow("Networking updates", "Preference saved locally; live networking updates are not connected.", state.settings.networkingUpdatesEnabled, { checked ->
                enablePreference { it.copy(notificationsEnabled = true, networkingUpdatesEnabled = checked) }
            }, enabled = state.settings.notificationsEnabled)
            PreferenceRow("General announcements", "Preference saved locally; no live announcement source is connected.", state.settings.generalAnnouncementsEnabled, { checked ->
                enablePreference { it.copy(notificationsEnabled = true, generalAnnouncementsEnabled = checked) }
            }, enabled = state.settings.notificationsEnabled)
            if (!permissionGranted || permissionHelp) {
                Text("Android notifications are off. Reminders stay saved but cannot be shown until notifications are allowed in system settings.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    runCatching { context.startActivity(intent) }
                }) { Text("Open notification settings") }
            }
        }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("History", style = MaterialTheme.typography.titleLarge)
                if (state.unreadCount > 0) TextButton(onClick = { repository.markAllRead() }) { Text("Mark all read") }
            }
        }
        if (state.items.isEmpty()) {
            item { EmptyState("No notifications yet", "Local notifications will appear here after a saved-session reminder is delivered.", icon = PhosphorIcons.Duotone.Bell) }
        } else {
            items(state.items, key = { it.id }) { item ->
                NotificationRow(item, onClick = { repository.markRead(item.id); selected = item.copy(read = true) })
            }
        }
    }
}

@Composable
private fun PreferenceRow(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun NotificationRow(item: LocalNotification, onClick: () -> Unit) {
    EventCard(
        title = item.title,
        description = "${item.type.label} · ${formatTime(item.createdAt)}",
        timeLabel = if (item.read) "Read" else "Unread",
        onClick = onClick,
        trailingContent = { if (!item.read) Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(50), modifier = Modifier.size(9.dp)) {} }
    )
}

private fun formatTime(millis: Long): String = runCatching {
    DateTimeFormatter.ofPattern("EEE, d MMM · HH:mm").withZone(ZoneId.of("Africa/Nairobi")).format(Instant.ofEpochMilli(millis))
}.getOrDefault("Date unavailable")
