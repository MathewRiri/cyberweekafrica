package com.cyberweekcompanion.app.feature.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Bell
import com.adamglin.phosphoricons.regular.Buildings
import com.adamglin.phosphoricons.regular.Gear
import com.adamglin.phosphoricons.regular.Info
import com.adamglin.phosphoricons.regular.ChatCircleText
import com.adamglin.phosphoricons.regular.Image
import com.adamglin.phosphoricons.regular.MapPin
import com.adamglin.phosphoricons.regular.Storefront
import com.adamglin.phosphoricons.regular.UserCircle
import com.adamglin.phosphoricons.regular.UsersThree
import com.cyberweekcompanion.app.R
import kotlinx.coroutines.launch

@Composable
fun GlobalNavigationDrawer(
    unreadCount: Int,
    onDestinationSelected: (DrawerDestination) -> Unit,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.fillMaxHeight(),
                drawerContainerColor = MaterialTheme.colorScheme.background,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            ) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 24.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp
                    ) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                androidx.compose.foundation.Image(painterResource(R.drawable.cyberweek_africa_logo), "CyberWeek Africa logo", Modifier.padding(4.dp).size(48.dp))
                            }
                            Column {
                                Text("CYBERWEEK AFRICA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text("Event companion", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    var currentSection = ""
                    drawerMenuEntries().forEach { entry ->
                        if (entry.section != currentSection) {
                            currentSection = entry.section
                            Text(entry.section, Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        val icon = drawerIcon(entry.destination)
                        NavigationDrawerItem(
                            label = { Text(entry.label, style = MaterialTheme.typography.bodyMedium) },
                            selected = false,
                            onClick = { scope.launch { drawerState.close(); onDestinationSelected(entry.destination) } },
                            icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            badge = {
                                val badgeLabel = if (entry.destination == DrawerDestination.NOTIFICATIONS) notificationBadgeLabel(unreadCount) else null
                                if (badgeLabel != null) {
                                    Badge { Text(badgeLabel) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        },
        content = { content { scope.launch { drawerState.open() } } }
    )
}

private fun drawerIcon(destination: DrawerDestination): ImageVector = when (destination) {
    DrawerDestination.ACCOUNT -> PhosphorIcons.Regular.UserCircle
    DrawerDestination.NOTIFICATIONS -> PhosphorIcons.Regular.Bell
    DrawerDestination.SPEAKERS, DrawerDestination.NETWORKING -> PhosphorIcons.Regular.UsersThree
    DrawerDestination.PARTNERS -> PhosphorIcons.Regular.Buildings
    DrawerDestination.EXHIBITION -> PhosphorIcons.Regular.Storefront
    DrawerDestination.FAQ -> PhosphorIcons.Regular.ChatCircleText
    DrawerDestination.GALLERY -> PhosphorIcons.Regular.Image
    DrawerDestination.VENUE_MAP -> PhosphorIcons.Regular.MapPin
    DrawerDestination.APP_SETTINGS -> PhosphorIcons.Regular.Gear
    DrawerDestination.ABOUT -> PhosphorIcons.Regular.Info
}
