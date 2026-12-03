package com.cyberweekcompanion.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.cyberweekcompanion.app.feature.home.components.AnnouncementsSection
import com.cyberweekcompanion.app.feature.home.components.HomeHeroCard
import com.cyberweekcompanion.app.feature.home.components.ProgrammePreview
import com.cyberweekcompanion.app.feature.home.components.QuickAccessGrid
import com.cyberweekcompanion.app.ui.components.EventCard
import com.cyberweekcompanion.app.ui.components.IconButton
import com.cyberweekcompanion.app.ui.components.SectionHeader
import com.cyberweekcompanion.app.ui.navigation.AppDestination
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

@Composable
fun HomeScreen(
    onNavigate: (AppDestination) -> Unit,
    onUnavailableAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("home-screen-list"),
        contentPadding = PaddingValues(
            horizontal = CyberWeekSpacing.md.dp,
            vertical = CyberWeekSpacing.sm.dp
        ),
        verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.lg.dp)
    ) {
        item(key = "top-bar") { HomeTopBar(onNotificationsClick = { onUnavailableAction("Notifications") }) }
        item(key = "welcome") { WelcomeSection() }
        item(key = "hero") { HomeHeroCard(onExploreProgramme = { onNavigate(AppDestination.AGENDA) }) }
        item(key = "programme-heading") {
            SectionHeader(
                title = "Programme preview",
                subtitle = "Explore the conference agenda",
                actionLabel = "Open Agenda",
                onAction = { onNavigate(AppDestination.AGENDA) }
            )
        }
        item(key = "programme-preview") { ProgrammePreview() }
        item(key = "quick-access-heading") {
            SectionHeader(title = "Quick access", subtitle = "Your shortcuts")
        }
        item(key = "quick-access-grid") {
            QuickAccessGrid(
                onMyAgendaClick = { onNavigate(AppDestination.AGENDA) },
                onUnavailableAction = onUnavailableAction
            )
        }
        item(key = "assistant-shortcut") { AssistantShortcut(onClick = { onNavigate(AppDestination.ASSISTANT) }) }
        item(key = "announcements-heading") {
            SectionHeader(title = "Announcements", subtitle = "Updates from the event team")
        }
        item(key = "announcements") { AnnouncementsSection() }
    }
}

@Composable
private fun HomeTopBar(onNotificationsClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "CyberWeek",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text("AFRICA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        IconButton(
            imageVector = Icons.Rounded.NotificationsNone,
            contentDescription = "Notifications",
            onClick = onNotificationsClick,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WelcomeSection() {
    Column(verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xxs.dp)) {
        Text("Welcome to", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("CyberWeek Africa", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun AssistantShortcut(onClick: () -> Unit) {
    EventCard(
        title = "Need a hand?",
        description = "Ask the FAQ assistant for help.",
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        leadingContent = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.QuestionAnswer, contentDescription = null, modifier = Modifier.padding(12.dp).size(22.dp))
            }
        }
    )
}
