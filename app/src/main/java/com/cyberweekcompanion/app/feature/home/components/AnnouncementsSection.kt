package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.Megaphone
import com.cyberweekcompanion.app.ui.components.EmptyState
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekPalette

@Composable
fun AnnouncementsSection(modifier: Modifier = Modifier) {
    val cardShape = RoundedCornerShape(CyberWeekCorners.large.dp)
    Surface(
        modifier = modifier.fillMaxWidth().shadow(
            elevation = 1.dp,
            shape = cardShape,
            ambientColor = CyberWeekPalette.Shadow,
            spotColor = CyberWeekPalette.Shadow
        ),
        color = MaterialTheme.colorScheme.surface,
        shape = cardShape
    ) {
        EmptyState(
            title = "No announcements yet",
            message = "Verified updates will appear here when they are shared.",
            icon = PhosphorIcons.Duotone.Megaphone
        )
    }
}
