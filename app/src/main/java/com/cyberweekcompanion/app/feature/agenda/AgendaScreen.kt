package com.cyberweekcompanion.app.feature.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.CalendarBlank
import com.adamglin.phosphoricons.regular.Clock
import com.adamglin.phosphoricons.regular.MagnifyingGlass
import com.adamglin.phosphoricons.regular.BookmarkSimple
import com.adamglin.phosphoricons.regular.FunnelSimple
import com.adamglin.phosphoricons.regular.X
import com.cyberweekcompanion.app.data.local.AgendaProgramSource
import com.cyberweekcompanion.app.data.local.MyAgendaDatabase
import com.cyberweekcompanion.app.data.local.SavedAgendaSession
import com.cyberweekcompanion.app.data.local.NotificationRepository
import com.cyberweekcompanion.app.data.local.LocalReminderScheduler
import com.cyberweekcompanion.app.data.local.SpeakerDirectorySource
import com.cyberweekcompanion.app.data.model.AgendaFilters
import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.SessionType
import com.cyberweekcompanion.app.data.model.cyberWeek2026Days
import com.cyberweekcompanion.app.data.model.filterAgendaSessions
import com.cyberweekcompanion.app.data.model.hasTimeOverlap
import com.cyberweekcompanion.app.feature.speakers.SpeakerDirectoryScreen
import com.cyberweekcompanion.app.feature.onboarding.ContextualGuidance
import com.cyberweekcompanion.app.ui.components.SearchField
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekPalette
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AgendaScreen(
    onMessage: (String) -> Unit = {},
    initialSessionId: String? = null,
    initialSpeakerId: String? = null,
    openSpeakerDirectoryOnStart: Boolean = false,
    onInitialNavigationConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val database = remember(context) { MyAgendaDatabase.get(context) }
    val notificationRepository = remember(context) { NotificationRepository.get(context) }
    val notificationState by notificationRepository.state.collectAsState()
    val allSessions = remember(context) { AgendaProgramSource.load(context) }
    val speakers = remember(context) { SpeakerDirectorySource.load(context) }
    val scope = rememberCoroutineScope()
    var savedRows by remember { mutableStateOf(emptyList<SavedAgendaSession>()) }
    var selectedDay by rememberSaveable { mutableStateOf(1) }
    var query by rememberSaveable { mutableStateOf("") }
    var filterDay by rememberSaveable { mutableStateOf<Int?>(null) }
    var allDays by rememberSaveable { mutableStateOf(false) }
    var filterPillar by rememberSaveable { mutableStateOf<String?>(null) }
    var filterType by rememberSaveable { mutableStateOf<SessionType?>(null) }
    var savedOnly by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedSession by remember { mutableStateOf<AgendaSession?>(null) }
    var showingSpeakers by rememberSaveable { mutableStateOf(false) }
    var selectedSpeakerProfileId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(initialSessionId, initialSpeakerId, openSpeakerDirectoryOnStart, allSessions) {
        if (initialSessionId != null) {
            allSessions.firstOrNull { it.id == initialSessionId }?.let { session ->
                selectedDay = session.dayIndex
                filterDay = session.dayIndex
                allDays = false
                query = ""
                filterPillar = null
                filterType = null
                savedOnly = false
                showingSpeakers = false
                selectedSession = session
            }
            onInitialNavigationConsumed()
        } else if (initialSpeakerId != null) {
            selectedSession = null
            selectedSpeakerProfileId = initialSpeakerId
            showingSpeakers = true
            onInitialNavigationConsumed()
        } else if (openSpeakerDirectoryOnStart) {
            selectedSession = null
            showingSpeakers = true
            onInitialNavigationConsumed()
        }
    }

    LaunchedEffect(database) { database.savedSessions().observeSaved().collect { savedRows = it } }
    val savedIds = remember(savedRows) { savedRows.mapTo(mutableSetOf()) { it.sessionId } }
    val savedSessions = remember(savedRows, allSessions) {
        val byId = allSessions.associateBy(AgendaSession::id)
        savedRows.mapNotNull { byId[it.sessionId] }
    }
    val effectiveDay = when {
        filterDay != null -> filterDay
        allDays -> null
        query.isNotBlank() || savedOnly -> null
        else -> selectedDay
    }
    val shown = remember(allSessions, query, effectiveDay, filterPillar, filterType, savedOnly, savedIds) {
        filterAgendaSessions(
            allSessions,
            AgendaFilters(query, effectiveDay, filterPillar, filterType, savedOnly),
            savedIds
        )
    }

    if (showingSpeakers) {
        SpeakerDirectoryScreen(
            speakers = speakers,
            sessions = allSessions,
            initialSpeakerId = selectedSpeakerProfileId,
            onBackToAgenda = { showingSpeakers = false; selectedSpeakerProfileId = null },
            onOpenSession = { sessionId ->
                allSessions.firstOrNull { it.id == sessionId }?.let { session ->
                    showingSpeakers = false
                    selectedDay = session.dayIndex
                    filterDay = session.dayIndex
                    allDays = false
                    query = ""
                    filterPillar = null
                    filterType = null
                    savedOnly = false
                    selectedSession = session
                }
            },
            modifier = modifier
        )
    } else Scaffold(modifier = modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).testTag("agenda-session-list"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("THE PROGRAMME", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    ContextualGuidance("agenda", "Use Filters to narrow the programme, search across sessions, or switch to My Agenda for saved sessions.")
                    Text("Agenda", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text("${com.cyberweekcompanion.app.data.model.CyberWeekEventIdentity.DATES} · Theme: ${com.cyberweekcompanion.app.data.model.CyberWeekEventIdentity.THEME}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Listed sessions are transcribed from the 2026 brochure; no 2027 programme has been supplied.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
            }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    cyberWeek2026Days.forEach { day ->
                        val isSelected = selectedDay == day.index
                        Surface(
                            modifier = Modifier.weight(1f).height(62.dp).testTag("agenda-day-tab-${day.index}").semantics { selected = isSelected }
                            .clickable(role = Role.Tab) { selectedDay = day.index; filterDay = null; allDays = false },
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(CyberWeekCorners.medium.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(day.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                Text(day.weekday.take(3), style = MaterialTheme.typography.labelSmall, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        when {
                            filterPillar != null -> filterPillar!!
                            filterDay != null -> cyberWeek2026Days[filterDay!! - 1].theme.name
                            allDays -> "All four days"
                            query.isNotBlank() -> "Searching all four days"
                            else -> cyberWeek2026Days[selectedDay - 1].theme.name
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { showFilters = true }, modifier = Modifier.height(44.dp).testTag("agenda-filter-button"), shape = RoundedCornerShape(CyberWeekCorners.medium.dp)) {
                            Icon(PhosphorIcons.Regular.FunnelSimple, null, Modifier.size(17.dp)); Spacer(Modifier.width(7.dp)); Text("Filters")
                        }
                        AssistChip(
                            onClick = { savedOnly = !savedOnly },
                            label = { Text("My Agenda") },
                            leadingIcon = { Icon(PhosphorIcons.Regular.BookmarkSimple, null, Modifier.size(16.dp)) },
                            shape = CircleShape
                        )
                        androidx.compose.material3.IconButton(onClick = { searchExpanded = !searchExpanded }, modifier = Modifier.size(48.dp).testTag("agenda-search-toggle")) { Icon(if (searchExpanded) PhosphorIcons.Regular.X else PhosphorIcons.Regular.MagnifyingGlass, if (searchExpanded) "Close search" else "Search agenda") }
                    }
                    if (query.isNotBlank() || filterDay != null || allDays || filterPillar != null || filterType != null || savedOnly) {
                        TextButton(onClick = { query = ""; filterDay = null; allDays = false; filterPillar = null; filterType = null; savedOnly = false }, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) { Text("Reset") }
                    }
                    if (searchExpanded) SearchField(value = query, onValueChange = { query = it }, placeholder = "Search the four-day programme", modifier = Modifier.testTag("agenda-search-field"), leadingIcon = PhosphorIcons.Regular.MagnifyingGlass, trailingIcon = if (query.isNotEmpty()) PhosphorIcons.Regular.X else null, onTrailingIconClick = { query = "" })
                }
            }
            if (query.isNotBlank() && filterDay == null && !savedOnly) {
                item { Text("SEARCHING ALL FOUR DAYS", Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            val grouped = shown.groupBy(AgendaSession::dayIndex)
            if (shown.isEmpty()) {
                item {
                    Surface(Modifier.fillMaxWidth().padding(horizontal = 24.dp), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (savedOnly) "Your saved sessions will appear here" else "No matching programme entries", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(if (savedOnly) "Save sessions from their details to build your personal agenda." else "Try a different search or clear one of the filters.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            grouped.forEach { (dayIndex, sessions) ->
                if (effectiveDay == null) item(key = "day-$dayIndex") {
                    val day = cyberWeek2026Days[dayIndex - 1]
                    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("DAY $dayIndex · ${day.weekday.uppercase()} ${day.date.dayOfMonth} OCTOBER", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(day.theme.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                items(sessions, key = AgendaSession::id) { session ->
                    AgendaSessionRow(session, session.id in savedIds, Modifier.padding(horizontal = 24.dp)) { selectedSession = session }
                }
            }
            item { Spacer(Modifier.height(22.dp)) }
        }
    }

    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }, sheetState = rememberModalBottomSheetState()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("Refine programme", style = MaterialTheme.typography.headlineSmall)
                Text("Day", style = MaterialTheme.typography.titleMedium)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = allDays, onClick = { filterDay = null; allDays = true }, label = { Text("All days") })
                    cyberWeek2026Days.forEach { day ->
                        FilterChip(
                            selected = filterDay == day.index || (filterDay == null && !allDays && selectedDay == day.index),
                            onClick = { filterDay = day.index; selectedDay = day.index; allDays = false },
                            label = { Text("Day ${day.index}") }
                        )
                    }
                }
                Text("Day theme", style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    FilterChip(selected = filterPillar == null, onClick = { filterPillar = null }, label = { Text("All themes") }, modifier = Modifier.fillMaxWidth())
                    cyberWeek2026Days.forEach { day ->
                        FilterChip(selected = filterPillar == day.theme.name, onClick = { filterPillar = day.theme.name }, label = { Text(day.theme.name) }, modifier = Modifier.fillMaxWidth())
                    }
                }
                Text("Session format", style = MaterialTheme.typography.titleMedium)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filterType == null, onClick = { filterType = null }, label = { Text("All formats") })
                    SessionType.entries.forEach { type -> FilterChip(selected = filterType == type, onClick = { filterType = type }, label = { Text(type.label) }) }
                }
                Button(onClick = { showFilters = false }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(CyberWeekCorners.button.dp)) { Text("Show programme") }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    selectedSession?.let { session ->
        val saved = session.id in savedIds
        androidx.compose.material3.ModalBottomSheet(onDismissRequest = { selectedSession = null }) {
            SessionDetail(
                session = session,
                saved = saved,
                reminderEnabled = session.id in notificationState.settings.reminderSessionIds,
                remindersAvailable = notificationState.settings.notificationsEnabled && notificationState.settings.agendaRemindersEnabled,
                onReminderChanged = { enabled ->
                    if (!notificationState.settings.notificationsEnabled || !notificationState.settings.agendaRemindersEnabled) {
                        onMessage("Enable local agenda reminders in Notifications settings first.")
                    } else {
                        notificationRepository.updateSettings { settings ->
                            settings.copy(reminderSessionIds = if (enabled) settings.reminderSessionIds + session.id else settings.reminderSessionIds - session.id)
                        }
                        scope.launch { LocalReminderScheduler.reconcile(context) }
                    }
                },
                onSave = {
                    scope.launch {
                        if (saved) {
                            database.savedSessions().remove(session.id)
                            notificationRepository.updateSettings { settings -> settings.copy(reminderSessionIds = settings.reminderSessionIds - session.id, scheduledSessionIds = settings.scheduledSessionIds - session.id) }
                            LocalReminderScheduler.cancel(context, session.id)
                        } else if (hasTimeOverlap(session, savedSessions)) {
                            onMessage("This session overlaps another session in My Agenda.")
                        } else {
                            database.savedSessions().insert(
                                SavedAgendaSession(session.id, session.dayIndex, session.date.toString(), session.start?.toString(), session.end?.toString(), session.title)
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun AgendaSessionRow(session: AgendaSession, saved: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(modifier.fillMaxWidth().testTag("agenda-session-${session.id}").clickable(role = Role.Button, onClick = onClick), verticalAlignment = Alignment.Top) {
        Column(Modifier.width(66.dp).padding(top = 17.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(session.start?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: session.publishedTime.ifBlank { "TIME TBC" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            if (session.end != null) Text(session.end.format(DateTimeFormatter.ofPattern("HH:mm")), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.padding(top = 18.dp).size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
        Spacer(Modifier.width(12.dp))
        Surface(Modifier.weight(1f), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(session.type?.label?.uppercase() ?: "PROGRAMME", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    if (saved) Icon(PhosphorIcons.Regular.BookmarkSimple, "Saved to My Agenda", Modifier.size(17.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Text(session.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (session.sourceAttribution.isNotBlank()) {
                    Text(session.sourceAttribution, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                }
            }
        }
    }
}

@Composable
private fun SessionDetail(session: AgendaSession, saved: Boolean, reminderEnabled: Boolean, remindersAvailable: Boolean, onReminderChanged: (Boolean) -> Unit, onSave: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("DAY ${session.dayIndex} · PAGE ${session.sourcePage}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(session.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(PhosphorIcons.Regular.Clock, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Text("${cyberWeek2026Days[session.dayIndex - 1].weekday}, ${session.date.dayOfMonth} October 2026 · ${session.publishedTime.ifBlank { "Time not specified" }}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Day theme", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(session.pillar.name, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        session.type?.let { type ->
            Text("Session format", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(type.label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        if (session.sourceAttribution.isNotBlank()) {
            Text("Speakers / format (as printed)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(session.sourceAttribution, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        Text("Source: CyberWeek Africa 2026 brochure, page ${session.sourcePage}.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (saved) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text("Session reminder", style = MaterialTheme.typography.titleSmall)
                    Text(if (remindersAvailable) "Remind before this session starts." else "Enable reminders in Notifications settings first.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = reminderEnabled, onCheckedChange = onReminderChanged, enabled = remindersAvailable || reminderEnabled)
            }
        }
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(CyberWeekCorners.button.dp), colors = ButtonDefaults.buttonColors()) {
            Icon(PhosphorIcons.Regular.BookmarkSimple, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(if (saved) "Remove from My Agenda" else "Save to My Agenda")
        }
        Spacer(Modifier.height(18.dp))
    }
}
