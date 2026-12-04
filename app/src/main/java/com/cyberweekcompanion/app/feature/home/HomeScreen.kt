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
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Bell
import com.adamglin.phosphoricons.regular.UserCircle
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
    notificationUnreadCount: Int = 0,
    onOpenNotifications: () -> Unit = { onUnavailableAction("Notifications") },
    onOpenAccount: () -> Unit = { onUnavailableAction("Account") },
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
        item(key = "top-bar") { HomeTopBar(notificationUnreadCount, onOpenNotifications, onOpenAccount) }
        item(key = "welcome") { WelcomeSection() }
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
private fun HomeTopBar(notificationUnreadCount: Int, onNotificationsClick: () -> Unit, onAccountClick: () -> Unit) {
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            BadgedBox(badge = { if (notificationUnreadCount > 0) Badge { Text(if (notificationUnreadCount > 99) "99+" else notificationUnreadCount.toString()) } }) {
                IconButton(
                    imageVector = PhosphorIcons.Regular.Bell,
                    contentDescription = if (notificationUnreadCount > 0) "Notifications, $notificationUnreadCount unread" else "Notifications",
                    onClick = onNotificationsClick,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                imageVector = PhosphorIcons.Regular.UserCircle,
                contentDescription = "Account and preferences",
                onClick = onAccountClick,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
