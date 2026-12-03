package com.cyberweekcompanion.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.duotone.CalendarBlank
import com.adamglin.phosphoricons.duotone.ChatCircleText
import com.adamglin.phosphoricons.duotone.House
import com.adamglin.phosphoricons.duotone.Sparkle
import com.adamglin.phosphoricons.duotone.UsersThree
import com.adamglin.phosphoricons.regular.CalendarBlank
import com.adamglin.phosphoricons.regular.ChatCircleText
import com.adamglin.phosphoricons.regular.House
import com.adamglin.phosphoricons.regular.Sparkle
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
    ASSISTANT("Assistant", PhosphorIcons.Regular.Sparkle, PhosphorIcons.Duotone.Sparkle),
    QUESTIONS("Questions", PhosphorIcons.Regular.ChatCircleText, PhosphorIcons.Duotone.ChatCircleText),
    SOCIAL("Social", PhosphorIcons.Regular.UsersThree, PhosphorIcons.Duotone.UsersThree)
}

@Composable
fun AppBottomNavigation(
    selectedDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = CyberWeekSpacing.gutter.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 353.dp).fillMaxWidth().height(60.dp),
            shape = CircleShape,
            color = CyberWeekPalette.NavInk,
            contentColor = CyberWeekPalette.OnPrimary
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AppDestination.entries.forEach { destination ->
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
        modifier = modifier.size(44.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = destination.label },
        contentAlignment = Alignment.Center
    ) {
        val isAssistant = destination == AppDestination.ASSISTANT
        val visualSize = if (isAssistant) 48.dp else 44.dp
        Surface(
            modifier = Modifier.size(visualSize).then(
                if (isAssistant) Modifier.offset(y = (-7).dp) else Modifier
            ),
            shape = CircleShape,
            color = when {
                isAssistant -> CyberWeekPalette.OnPrimary
                selected -> CyberWeekPalette.NavSelection
                else -> Color.Transparent
            },
            shadowElevation = if (isAssistant) 3.dp else 0.dp,
            tonalElevation = if (isAssistant) 2.dp else 0.dp
        ) {
            Icon(
                imageVector = if (selected) destination.activeIcon else destination.inactiveIcon,
                contentDescription = null,
                modifier = Modifier.padding(if (isAssistant) 14.dp else 12.dp).size(20.dp),
                tint = when {
                    isAssistant -> CyberWeekPalette.Primary
                    selected -> CyberWeekPalette.OnPrimary
                    else -> CyberWeekPalette.NavInactive
                }
            )
        }
    }
}
