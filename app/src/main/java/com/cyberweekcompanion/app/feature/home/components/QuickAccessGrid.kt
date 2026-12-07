package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.ArrowRight
import com.adamglin.phosphoricons.duotone.Buildings
import com.adamglin.phosphoricons.duotone.CalendarBlank
import com.adamglin.phosphoricons.duotone.Storefront
import com.adamglin.phosphoricons.duotone.UsersThree
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

private enum class QuickAccessAction(val label: String, val icon: ImageVector) {
    MY_AGENDA("My Agenda", PhosphorIcons.Duotone.CalendarBlank),
    NETWORKING("Networking", PhosphorIcons.Duotone.UsersThree),
    EXHIBITION("Exhibition Centre", PhosphorIcons.Duotone.Buildings),
    SPONSORS("Partners & Sponsors", PhosphorIcons.Duotone.Storefront)
}

@Composable
fun QuickAccessGrid(
    onMyAgendaClick: () -> Unit,
    onExhibitionClick: () -> Unit,
    onUnavailableAction: (String) -> Unit,
    onNetworkingClick: () -> Unit = { onUnavailableAction("Networking") },
    onPartnersClick: () -> Unit = { onUnavailableAction("Partners & Sponsors directory") },
    modifier: Modifier = Modifier
) {
    val actions = QuickAccessAction.entries
    val shape = RoundedCornerShape(CyberWeekCorners.large.dp)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = shape
    ) {
        Column {
            actions.forEachIndexed { index, action ->
                QuickAccessRow(
                    action = action,
                    onClick = {
                        when (action) {
                            QuickAccessAction.MY_AGENDA -> onMyAgendaClick()
                            QuickAccessAction.NETWORKING -> onNetworkingClick()
                            QuickAccessAction.EXHIBITION -> onExhibitionClick()
                            QuickAccessAction.SPONSORS -> onPartnersClick()
                        }
                    }
                )
                if (index < actions.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 72.dp, end = CyberWeekSpacing.md.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAccessRow(action: QuickAccessAction, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = CyberWeekSpacing.md.dp, vertical = CyberWeekSpacing.xs.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp)
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(CyberWeekCorners.medium.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            text = action.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Icon(
            imageVector = PhosphorIcons.Duotone.ArrowRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
