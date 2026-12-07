package com.cyberweekcompanion.app.feature.speakers

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.MagnifyingGlass
import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.AgendaSpeaker
import com.cyberweekcompanion.app.ui.components.EventCard
import com.cyberweekcompanion.app.ui.components.SearchField
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing
import java.time.format.DateTimeFormatter

@Composable
fun SpeakerDirectoryScreen(
    speakers: List<AgendaSpeaker>,
    sessions: List<AgendaSession>,
    onBackToAgenda: () -> Unit,
    onOpenSession: (String) -> Unit,
    initialSpeakerId: String? = null,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedSpeakerId by rememberSaveable { mutableStateOf(initialSpeakerId) }
    val selectedSpeaker = speakers.firstOrNull { it.id == selectedSpeakerId }

    BackHandler {
        if (selectedSpeakerId != null) selectedSpeakerId = null else onBackToAgenda()
    }

    if (selectedSpeaker != null) {
        SpeakerProfileScreen(
            speaker = selectedSpeaker,
            sessions = sessions,
            onBack = { selectedSpeakerId = null },
            onOpenSession = onOpenSession,
            modifier = modifier
        )
    } else {
        val filtered = speakers.filter { speaker ->
            val searchable = listOfNotNull(
                speaker.fullName,
                speaker.professionalTitle,
                speaker.organisation,
                speaker.sourceCaption
            )
            query.isBlank() || searchable.any { it.contains(query.trim(), ignoreCase = true) }
        }
        LazyColumn(
            modifier = modifier.fillMaxSize().testTag("speaker-directory-list"),
            contentPadding = PaddingValues(horizontal = CyberWeekSpacing.gutter.dp, vertical = CyberWeekSpacing.md.dp),
            verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().widthIn(max = 680.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onBackToAgenda, modifier = Modifier.height(48.dp)) { Text("←  Back to Agenda") }
                    Text("PUBLISHED DIRECTORY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Text("Speakers", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        "${speakers.size} names from the published speaker directory.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SearchField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "Search speakers",
                        leadingIcon = PhosphorIcons.Regular.MagnifyingGlass,
                        modifier = Modifier.testTag("speaker-search")
                    )
                }
            }
            if (filtered.isEmpty()) {
                item {
                    Surface(
                        Modifier.fillMaxWidth().widthIn(max = 680.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(CyberWeekCorners.large.dp)
                    ) {
                        Column(Modifier.padding(CyberWeekSpacing.cardPadding.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("No speakers found", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("Try a different name or affiliation.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(filtered, key = AgendaSpeaker::id) { speaker ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SpeakerCard(
                        speaker = speaker,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                        onClick = { selectedSpeakerId = speaker.id }
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun SpeakerCard(speaker: AgendaSpeaker, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(CyberWeekCorners.large.dp)
    ) {
        Row(
            Modifier.padding(CyberWeekSpacing.cardPadding.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp)
        ) {
            SpeakerInitials(speaker, size = 52.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(speaker.fullName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    speaker.organisation?.let { org -> listOfNotNull(speaker.professionalTitle, org).joinToString(" · ") }
                        ?: speaker.professionalTitle
                        ?: speaker.sourceCaption
                        ?: "Published title or affiliation not legible",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SpeakerProfileScreen(
    speaker: AgendaSpeaker,
    sessions: List<AgendaSession>,
    onBack: () -> Unit,
    onOpenSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val related = speaker.relatedSessionIds.mapNotNull { id -> sessions.firstOrNull { it.id == id } }
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("speaker-profile-screen"),
        contentPadding = PaddingValues(horizontal = CyberWeekSpacing.gutter.dp, vertical = CyberWeekSpacing.md.dp),
        verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth().widthIn(max = 680.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("←  Back to speakers") }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    SpeakerInitials(speaker, size = 88.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(speaker.fullName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                        speaker.professionalTitle?.let { Text(it, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface) }
                        speaker.organisation?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
                if (speaker.professionalTitle == null && speaker.organisation == null) {
                    Text(
                        speaker.sourceCaption ?: "The source did not provide a legible title or affiliation.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (!speaker.sourceCaption.isNullOrBlank()) {
                    Text("Brochure caption: ${speaker.sourceCaption}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                speaker.sourceReviewNote?.let { note ->
                    Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (speaker.biography != null) {
                    Text(speaker.biography, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                if (related.isNotEmpty()) {
                    Text("Sessions in the published programme", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        items(related, key = AgendaSession::id) { session ->
            val time = listOfNotNull(session.start, session.end).joinToString("–") { it.format(DateTimeFormatter.ofPattern("HH:mm")) }
            EventCard(
                title = session.title,
                description = "${session.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"))}${if (time.isNotBlank()) " · $time" else ""}",
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                onClick = { onOpenSession(session.id) }
            )
        }
        item {
            if (related.isEmpty()) Spacer(Modifier.height(1.dp))
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SpeakerInitials(speaker: AgendaSpeaker, size: androidx.compose.ui.unit.Dp) {
    val name = speaker.fullName
        .replace(Regex("(?i)^(H\\.E\\s+Hon\\.?|Hon\\.?|Eng\\.?|Dr\\.?|Prof\\.?|Col\\s*\\(Dr\\)|Mr\\.?|Ms\\.?|Mrs\\.?)\\s*"), "")
        .replace(Regex(",\\s*(EGH|PhD|CBS|EBS).*$", RegexOption.IGNORE_CASE), "")
    val initials = name.split(Regex("\\s+")).filter(String::isNotBlank).take(2).joinToString("") { it.take(1).uppercase() }
    Surface(
        modifier = Modifier.size(size).testTag("speaker-avatar-fallback-${speaker.id}"),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(initials, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
