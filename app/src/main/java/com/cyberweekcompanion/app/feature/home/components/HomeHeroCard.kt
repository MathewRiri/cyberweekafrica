package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.CalendarBlank
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing
import com.cyberweekcompanion.app.ui.theme.CyberWeekPalette

@Composable
fun HomeHeroCard(onExploreProgramme: () -> Unit, modifier: Modifier = Modifier) {
    val cardShape = RoundedCornerShape(CyberWeekCorners.large.dp)
    Surface(
        modifier = modifier.fillMaxWidth().shadow(
            elevation = 1.dp,
            shape = cardShape,
            ambientColor = CyberWeekPalette.Shadow,
            spotColor = CyberWeekPalette.Shadow
        ),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = cardShape
    ) {
        Column(
            modifier = Modifier.padding(CyberWeekSpacing.cardPadding.dp),
            verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp)
        ) {
            Text("CYBERWEEK AFRICA", style = MaterialTheme.typography.labelMedium)
            Text(
                "A safer digital future, together.",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                "Your CyberWeek Africa experience, all in one place.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onExploreProgramme,
                modifier = Modifier.padding(top = CyberWeekSpacing.xs.dp),
                shape = RoundedCornerShape(CyberWeekCorners.button.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(PhosphorIcons.Duotone.CalendarBlank, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Explore programme", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
