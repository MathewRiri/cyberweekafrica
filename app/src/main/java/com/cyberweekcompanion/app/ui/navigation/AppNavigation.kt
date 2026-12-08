package com.cyberweekcompanion.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.duotone.CalendarBlank
import com.adamglin.phosphoricons.duotone.ChatCircleText
import com.adamglin.phosphoricons.duotone.House
import com.adamglin.phosphoricons.duotone.Image
import com.adamglin.phosphoricons.duotone.UsersThree
import com.adamglin.phosphoricons.regular.CalendarBlank
import com.adamglin.phosphoricons.regular.ChatCircleText
import com.adamglin.phosphoricons.regular.House
import com.adamglin.phosphoricons.regular.Image
import com.adamglin.phosphoricons.regular.UsersThree
import com.cyberweekcompanion.app.ui.theme.CyberWeekPalette
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

enum class AppDestination(
    val label: String,
    val inactiveIcon: ImageVector,
    val activeIcon: ImageVector
) {
    HOME("Home", PhosphorIcons.Regular.House, PhosphorIcons.Duotone.House),
    AGENDA("Agenda", PhosphorIcons.Regular.CalendarBlank, PhosphorIcons.Duotone.CalendarBlank),
    QUESTIONS("Questions", PhosphorIcons.Regular.ChatCircleText, PhosphorIcons.Duotone.ChatCircleText),
    SOCIAL("Social", PhosphorIcons.Regular.UsersThree, PhosphorIcons.Duotone.UsersThree),
    CHAT("Chat", PhosphorIcons.Regular.ChatCircleText, PhosphorIcons.Duotone.ChatCircleText),
    GALLERY("Gallery", PhosphorIcons.Regular.Image, PhosphorIcons.Duotone.Image)
}

val bottomNavigationDestinations = listOf(AppDestination.HOME, AppDestination.AGENDA, AppDestination.QUESTIONS, AppDestination.SOCIAL, AppDestination.CHAT)

@Composable
fun AppBottomNavigation(
    selectedDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = CyberWeekSpacing.xs.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(72.dp).testTag("bottom-navigation-bar"),
            shape = CircleShape,
            color = CyberWeekPalette.NavInk,
            contentColor = CyberWeekPalette.OnPrimary
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                bottomNavigationDestinations.forEach { destination ->
                    BottomNavigationItem(
                        destination = destination,
                        selected = destination == selectedDestination,
                        onClick = { onDestinationSelected(destination) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavigationItem(
    destination: AppDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.height(64.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = destination.label },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = if (selected) CyberWeekPalette.OnPrimary else Color.Transparent,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (selected) destination.activeIcon else destination.inactiveIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (selected) CyberWeekPalette.Primary else CyberWeekPalette.NavInactive
                    )
                }
            }
            Text(
                destination.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                color = if (selected) CyberWeekPalette.OnPrimary else CyberWeekPalette.NavInactive,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}
