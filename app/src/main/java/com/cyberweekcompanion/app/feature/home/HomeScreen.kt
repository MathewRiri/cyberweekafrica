package com.cyberweekcompanion.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.List
import com.cyberweekcompanion.app.feature.home.components.AnnouncementsSection
import com.cyberweekcompanion.app.feature.home.components.HomeHeroCard
import com.cyberweekcompanion.app.feature.home.components.PartnersPreview
import com.cyberweekcompanion.app.feature.home.components.ProgrammePreview
import com.cyberweekcompanion.app.feature.home.components.QuickAccessGrid
import com.cyberweekcompanion.app.data.local.AgendaProgramSource
import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.PartnerCatalog
import com.cyberweekcompanion.app.ui.components.IconButton
import com.cyberweekcompanion.app.ui.components.SectionHeader
import com.cyberweekcompanion.app.ui.navigation.AppDestination
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing
import java.time.LocalTime

@Composable
fun HomeScreen(
    onNavigate: (AppDestination) -> Unit,
    onUnavailableAction: (String) -> Unit,
    onOpenSpeakers: () -> Unit = {},
    onOpenExhibition: () -> Unit = { onUnavailableAction("Exhibition Centre") },
    partners: PartnerCatalog = PartnerCatalog.EMPTY,
    onOpenPartners: () -> Unit = { onUnavailableAction("Sponsors and Exhibitors") },
    onOpenMenu: () -> Unit = { onUnavailableAction("App menu") },
    showFirstUseGuidance: Boolean = false,
    onDismissFirstUseGuidance: () -> Unit = {},
    onOpenProgrammeSession: (String) -> Unit = { onNavigate(AppDestination.AGENDA) },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val featuredProgramme: AgendaSession? = remember(context) {
        AgendaProgramSource.load(context)
            .filter { it.dayIndex == 1 }
            .minByOrNull { it.start ?: LocalTime.MAX }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("home-screen-list"),
        contentPadding = PaddingValues(
            horizontal = CyberWeekSpacing.gutter.dp,
            vertical = CyberWeekSpacing.sm.dp
        ),
        verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.sectionGap.dp)
    ) {
        item(key = "top-bar") { HomeTopBar(onOpenMenu) }
        item(key = "welcome") { WelcomeSection() }
        if (showFirstUseGuidance) item(key = "first-use-guidance") { FirstUseGuidance(onDismissFirstUseGuidance) }
        item(key = "hero") { HomeHeroCard(onExploreProgramme = { onNavigate(AppDestination.AGENDA) }) }
        item(key = "programme-heading") {
            SectionHeader(
                title = "Agenda",
                subtitle = "Official programme",
                actionLabel = "View Agenda",
                onAction = { onNavigate(AppDestination.AGENDA) }
            )
        }
        item(key = "programme-preview") {
            ProgrammePreview(session = featuredProgramme, onOpenSession = onOpenProgrammeSession)
        }
        item(key = "speakers-heading") {
            SectionHeader(
                title = "Speakers",
                subtitle = "Published 2026 speaker directory",
                actionLabel = "Browse speakers",
                onAction = onOpenSpeakers
            )
        }
        item(key = "partners-heading") {
            SectionHeader(title = "Partners & Sponsors", subtitle = "Verified event organisations", actionLabel = "View all", onAction = onOpenPartners)
        }
        item(key = "partners-preview") { PartnersPreview(catalog = partners, onViewAll = onOpenPartners) }
        item(key = "quick-access-heading") {
            SectionHeader(title = "Quick access", subtitle = "Explore the event companion")
        }
        item(key = "quick-access-grid") {
            QuickAccessGrid(
                onMyAgendaClick = { onNavigate(AppDestination.AGENDA) },
                onExhibitionClick = onOpenExhibition,
                onPartnersClick = onOpenPartners,
                onUnavailableAction = onUnavailableAction
            )
        }
        item(key = "announcements-heading") {
            SectionHeader(title = "Announcements", subtitle = "Updates from the event team")
        }
        item(key = "announcements") { AnnouncementsSection() }
    }
}

@Composable
private fun HomeTopBar(onMenuClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "CYBERWEEK AFRICA",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Conference companion",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(
            imageVector = PhosphorIcons.Regular.List,
            contentDescription = "Open app menu",
            onClick = onMenuClick,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FirstUseGuidance(onDismiss: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("A quick way around", style = MaterialTheme.typography.titleSmall)
            Text("Use the five icons below for Home, Agenda, Assistant, Questions and Social. Open the menu above for Account, Notifications, speakers and other event features. Save a session in Agenda to find it later in My Agenda.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Got it") }
        }
    }
}

@Composable
private fun WelcomeSection() {
    Column(verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xxs.dp)) {
        Text("HELLO", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "Welcome to your conference companion",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
