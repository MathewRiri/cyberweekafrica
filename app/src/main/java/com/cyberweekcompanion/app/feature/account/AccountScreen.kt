package com.cyberweekcompanion.app.feature.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.data.local.LocalReminderScheduler
import com.cyberweekcompanion.app.data.local.MyAgendaDatabase
import com.cyberweekcompanion.app.data.local.NotificationRepository
import com.cyberweekcompanion.app.data.local.ThemePreferenceRepository
import com.cyberweekcompanion.app.data.local.NetworkingProfileEntity
import com.cyberweekcompanion.app.data.model.NotificationSettings
import com.cyberweekcompanion.app.data.model.toModel
import com.cyberweekcompanion.app.data.model.toEntity
import com.cyberweekcompanion.app.feature.networking.MyQrScreen
import com.cyberweekcompanion.app.feature.networking.ProfileEditor
import com.cyberweekcompanion.app.feature.notifications.NotificationsScreen
import com.cyberweekcompanion.app.ui.components.EventCard
import com.cyberweekcompanion.app.ui.components.PrimaryButton
import com.cyberweekcompanion.app.ui.components.SecondaryButton
import com.cyberweekcompanion.app.ui.theme.ThemeMode
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private enum class AccountPage { OVERVIEW, SETTINGS, EDIT_PROFILE, QR, NOTIFICATIONS }

@Composable
fun AccountScreen(
    database: MyAgendaDatabase,
    themePreferences: ThemePreferenceRepository,
    notificationRepository: NotificationRepository,
    onClose: () -> Unit,
    onOpenAgenda: () -> Unit,
    onOpenQuestions: () -> Unit,
    onOpenNetworking: () -> Unit,
    onReplayOnboarding: () -> Unit,
    startAtSettings: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appVersion = remember(context) { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "Unavailable" }.getOrDefault("Unavailable") }
    val dao = database.networking()
    val profile by dao.observeProfile().collectAsState(initial = null)
    val connections by dao.observeConnections().collectAsState(initial = emptyList())
    val savedSessions by database.savedSessions().observeSaved().collectAsState(initial = emptyList())
    val theme by themePreferences.mode.collectAsState()
    val notifications by notificationRepository.state.collectAsState()
    val scope = rememberCoroutineScope()
    var page by remember(startAtSettings) { mutableStateOf(if (startAtSettings) AccountPage.SETTINGS else AccountPage.OVERVIEW) }
    var confirmation by remember { mutableStateOf<AccountDataAction?>(null) }

    when (page) {
        AccountPage.EDIT_PROFILE -> ProfileEditor(
            existing = profile,
            onBack = { page = AccountPage.OVERVIEW },
            onSave = { model -> scope.launch { dao.saveProfile(model.toEntity()); page = AccountPage.OVERVIEW } },
            onDelete = { scope.launch { dao.deleteProfile(); dao.clearConnections(); page = AccountPage.OVERVIEW } },
            modifier = modifier,
            backLabel = "Account",
            allowDelete = false
        )
        AccountPage.QR -> MyQrScreen(profile?.toModel(), context, onBack = { page = AccountPage.OVERVIEW }, onEdit = { page = AccountPage.EDIT_PROFILE }, modifier = modifier, backLabel = "Account")
        AccountPage.NOTIFICATIONS -> NotificationsScreen(
            repository = notificationRepository,
            onClose = { page = AccountPage.OVERVIEW },
            onOpenSession = { page = AccountPage.OVERVIEW; onOpenAgenda() },
            modifier = modifier
        )
        AccountPage.OVERVIEW, AccountPage.SETTINGS -> AccountOverview(
            profile = profile,
            connectionCount = connections.size,
            savedSessionCount = savedSessions.size,
            theme = theme,
            unreadCount = notifications.unreadCount,
            notificationCount = notifications.items.size,
            settingsOnly = page == AccountPage.SETTINGS,
            onBack = { if (page == AccountPage.SETTINGS) page = AccountPage.OVERVIEW else onClose() },
            onEditProfile = { page = AccountPage.EDIT_PROFILE },
            onOpenQr = { page = AccountPage.QR },
            onOpenNotifications = { page = AccountPage.NOTIFICATIONS },
            onThemeChanged = themePreferences::set,
            onOpenAgenda = onOpenAgenda,
            onOpenQuestions = onOpenQuestions,
            onOpenNetworking = onOpenNetworking,
            onOpenSettings = { page = AccountPage.SETTINGS },
            onReplayOnboarding = onReplayOnboarding,
            onConfirmation = { confirmation = it },
            appVersion = appVersion,
            modifier = modifier
        )
    }

    confirmation?.let { action ->
        val (title, explanation, confirmLabel) = when (action) {
            AccountDataAction.CLEAR_NETWORKING -> Triple("Clear networking data?", "Your local attendee profile and all saved connections will be deleted from this device. Saved Agenda sessions, reminders, and event content are not affected.", "Clear networking data")
            AccountDataAction.CLEAR_NOTIFICATION_HISTORY -> Triple("Clear notification history?", "All local notification history and read states will be removed. Your notification preferences remain unchanged.", "Clear history")
            AccountDataAction.RESET_PREFERENCES -> Triple("Reset personal preferences?", "Appearance returns to System default and notification preferences are turned off. Your profile, connections, saved Agenda sessions, and notification history remain.", "Reset preferences")
        }
        AlertDialog(
            onDismissRequest = { confirmation = null },
            title = { Text(title) },
            text = { Text(explanation) },
            confirmButton = {
                TextButton(onClick = {
                    when (confirmedAccountDataAction(action, confirmed = true)) {
                        AccountDataAction.CLEAR_NETWORKING -> scope.launch { dao.deleteProfile(); dao.clearConnections() }
                        AccountDataAction.CLEAR_NOTIFICATION_HISTORY -> notificationRepository.clearHistory()
                        AccountDataAction.RESET_PREFERENCES -> {
                            val settings = notificationRepository.state.value.settings
                            (settings.scheduledSessionIds + settings.reminderSessionIds).forEach { LocalReminderScheduler.cancel(context, it) }
                            themePreferences.set(ThemeMode.SYSTEM)
                            notificationRepository.updateSettings { NotificationSettings() }
                            scope.launch(Dispatchers.IO) { LocalReminderScheduler.reconcile(context) }
                        }
                        null -> Unit
                    }
                    confirmation = null
                }) { Text(confirmLabel, color = if (action == AccountDataAction.CLEAR_NETWORKING) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
            },
            dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Cancel") } }
        )
    }
}

@Composable
internal fun AccountOverview(
    profile: NetworkingProfileEntity?,
    connectionCount: Int,
    savedSessionCount: Int,
    theme: ThemeMode,
    unreadCount: Int,
    notificationCount: Int,
    onBack: () -> Unit,
    settingsOnly: Boolean,
    onEditProfile: () -> Unit,
    onOpenQr: () -> Unit,
    onOpenNotifications: () -> Unit,
    onThemeChanged: (ThemeMode) -> Unit,
    onOpenAgenda: () -> Unit,
    onOpenQuestions: () -> Unit,
    onOpenNetworking: () -> Unit,
    onOpenSettings: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onConfirmation: (AccountDataAction) -> Unit,
    appVersion: String,
    modifier: Modifier
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) { Text(if (settingsOnly) "←  Back to Account" else "←  Back to Home") }
        Text(if (settingsOnly) "App Settings" else "Account & Profile", style = MaterialTheme.typography.headlineMedium)
        Text(if (settingsOnly) "Personalise the app and manage its local data." else "Your profile and choices are stored on this device. An account or verified event identity is not required.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (!settingsOnly) EventCard(
            title = profile?.fullName ?: "Your attendee profile",
            description = if (profile == null) "Add only the details you want to use for attendee networking." else listOf(profile.professionalTitle, profile.organisation).filter(String::isNotBlank).joinToString(" · ").ifBlank { "Local attendee profile" },
            timeLabel = if (profile == null) "Not created" else "Saved on this device"
        )
        if (!settingsOnly) PrimaryButton(if (profile == null) "Create profile" else "Edit profile", onEditProfile, modifier = Modifier.fillMaxWidth())
        if (!settingsOnly && profile != null) {
            SecondaryButton("My networking QR", onOpenQr, modifier = Modifier.fillMaxWidth())
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(CyberWeekCorners.large.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PROFILE VISIBILITY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Only your name and the details checked as public are included when you share your QR. The QR uses the latest saved profile. No profile is hosted online.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val public = profile.publicFields.split(',').filter(String::isNotBlank).toSet()
                    val fields = listOf("professionalTitle" to "Professional title", "organisation" to "Organisation", "interests" to "Professional interests", "introduction" to "Introduction", "email" to "Professional email", "website" to "Website or LinkedIn")
                    Text("Shared: " + (listOf("Name") + fields.filter { it.first in public }.map { it.second }).joinToString(", "), style = MaterialTheme.typography.bodySmall)
                    val privateLabels = fields.filter { it.first !in public && profileFieldValue(profile, it.first).isNotBlank() }.map { it.second }
                    if (privateLabels.isNotEmpty()) Text("Kept private: ${privateLabels.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text("PERSONALISATION", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(CyberWeekCorners.large.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Text("Choose how the app looks.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf(ThemeMode.SYSTEM to "System default", ThemeMode.LIGHT to "Light", ThemeMode.DARK to "Dark").forEach { (option, label) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = theme == option, onClick = { onThemeChanged(option) })
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        EventCard(title = "Notifications${if (unreadCount > 0) " · $unreadCount unread" else ""}", description = "Manage local alerts, saved-session reminders and notification history.", onClick = onOpenNotifications)
        EventCard(title = "My Agenda", description = "$savedSessionCount saved ${if (savedSessionCount == 1) "session" else "sessions"} · review your saved programme", onClick = onOpenAgenda)
        EventCard(title = "Questions & help", description = "Browse event information and answers in Questions.", onClick = onOpenQuestions)
        if (!settingsOnly) {
            EventCard(title = "Networking", description = "$connectionCount locally saved ${if (connectionCount == 1) "connection" else "connections"} · QR sharing is always your choice", onClick = onOpenNetworking)
            EventCard(title = "App Settings", description = "Appearance, notification and local data preferences.", onClick = onOpenSettings)
        }

        Text("LOCAL DATA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("Clearing one item below does not clear other local data or official event content.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SecondaryButton("Clear notification history ($notificationCount)", { onConfirmation(AccountDataAction.CLEAR_NOTIFICATION_HISTORY) }, modifier = Modifier.fillMaxWidth(), enabled = notificationCount > 0)
        TextButton(onClick = { onConfirmation(AccountDataAction.RESET_PREFERENCES) }, modifier = Modifier.align(Alignment.Start)) { Text("Reset appearance and notification preferences") }
        TextButton(onClick = { onConfirmation(AccountDataAction.CLEAR_NETWORKING) }, modifier = Modifier.align(Alignment.Start)) { Text("Clear profile and saved connections", color = MaterialTheme.colorScheme.error) }
        TextButton(onClick = onReplayOnboarding, modifier = Modifier.align(Alignment.Start)) { Text("Replay the introduction") }
        Text("Your profile, connections, saved sessions, and notification history stay on this device and are not synced. Questions are not retained after you leave that screen.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("App version $appVersion", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun profileFieldValue(profile: NetworkingProfileEntity, field: String): String = when (field) {
    "professionalTitle" -> profile.professionalTitle
    "organisation" -> profile.organisation
    "interests" -> profile.interests
    "introduction" -> profile.introduction
    "email" -> profile.email
    "website" -> profile.website
    else -> ""
}
