package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.CalendarBlank
import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.ProgrammeStatus
import com.cyberweekcompanion.app.data.model.programmeStatus
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing
import java.time.format.DateTimeFormatter

@Composable
fun ProgrammePreview(
    session: AgendaSession?,
    onOpenSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (session == null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(CyberWeekCorners.large.dp)
        ) {
            Text(
                "The published programme is unavailable.",
                Modifier.padding(CyberWeekSpacing.cardPadding.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val status = programmeStatus(session)
    val date = session.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"))
    val time = listOfNotNull(session.start, session.end)
        .joinToString("–") { it.format(DateTimeFormatter.ofPattern("HH:mm")) }
    val contentDescription = buildString {
        append("Open agenda session: ")
        append(session.title)
        append(". ")
        append(date)
        if (time.isNotBlank()) append(". $time")
        if (session.sourceAttribution.isNotBlank()) append(". ${session.sourceAttribution}")
    }

    Surface(
        modifier = modifier.fillMaxWidth()
            .testTag("home-featured-programme")
            .semantics(mergeDescendants = true) { this.contentDescription = contentDescription }
            .clickable(role = Role.Button) { onOpenSession(session.id) },
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(CyberWeekCorners.large.dp)
    ) {
        Column(Modifier.padding(CyberWeekSpacing.cardPadding.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(CyberWeekCorners.medium.dp)
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Icon(PhosphorIcons.Duotone.CalendarBlank, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Text("FEATURED PROGRAMME", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(status.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(session.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(date, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(time, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                if (session.sourceAttribution.isNotBlank()) {
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(session.sourceAttribution, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("View Agenda session", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}
