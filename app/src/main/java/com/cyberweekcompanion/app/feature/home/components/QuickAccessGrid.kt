package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Storefront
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
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

private enum class QuickAccessAction(val label: String, val icon: ImageVector) {
    MY_AGENDA("My Agenda", Icons.Rounded.CalendarMonth),
    NETWORKING("Networking", Icons.Rounded.Groups),
    EXHIBITION("Exhibition Centre", Icons.Rounded.Apartment),
    SPONSORS("Sponsors and Exhibitors", Icons.Rounded.Storefront)
}

@Composable
fun QuickAccessGrid(
    onMyAgendaClick: () -> Unit,
    onUnavailableAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.sm.dp)) {
        QuickAccessAction.entries.chunked(2).forEach { rowActions ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CyberWeekSpacing.sm.dp)) {
                rowActions.forEach { action ->
                    QuickAccessCard(action, onClick = {
                        when (action) {
                            QuickAccessAction.MY_AGENDA -> onMyAgendaClick()
                            QuickAccessAction.NETWORKING -> onUnavailableAction("Networking")
                            QuickAccessAction.EXHIBITION -> onUnavailableAction("Exhibition Centre")
                            QuickAccessAction.SPONSORS -> onUnavailableAction("Sponsors and Exhibitors")
                        }
                    }, modifier = Modifier.weight(1f))
                }
                if (rowActions.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickAccessCard(action: QuickAccessAction, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 116.dp).clickable(role = Role.Button, onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(CyberWeekCorners.medium.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(CyberWeekSpacing.md.dp),
            verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.sm.dp)
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    modifier = Modifier.padding(9.dp).size(20.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(action.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
