package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.ui.components.EmptyState
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

@Composable
fun AnnouncementsSection(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(CyberWeekCorners.large.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        EmptyState(
            title = "No announcements yet",
            message = "Verified updates will appear here when they are shared.",
            icon = Icons.Rounded.Campaign,
            modifier = Modifier.padding(vertical = CyberWeekSpacing.xs.dp)
        )
    }
}
