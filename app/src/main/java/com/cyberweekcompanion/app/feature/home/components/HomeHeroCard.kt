package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.ui.components.PrimaryButton
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

@Composable
fun HomeHeroCard(onExploreProgramme: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(CyberWeekCorners.large.dp)
    ) {
        Column(
            modifier = Modifier.padding(CyberWeekSpacing.lg.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(CyberWeekSpacing.sm.dp)
        ) {
            Text("CYBERWEEK AFRICA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                "A safer digital future, together.",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                "Your CyberWeek Africa experience, all in one place.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            PrimaryButton(
                text = "Explore programme",
                onClick = onExploreProgramme,
                modifier = Modifier.padding(top = CyberWeekSpacing.xxs.dp),
                leadingIcon = Icons.Rounded.CalendarMonth
            )
        }
    }
}
