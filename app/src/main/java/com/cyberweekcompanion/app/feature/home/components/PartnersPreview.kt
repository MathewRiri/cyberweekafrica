package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.Storefront
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing
import com.cyberweekcompanion.app.data.model.PartnerCatalog

@Composable
fun PartnersPreview(catalog: PartnerCatalog, onViewAll: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(CyberWeekCorners.large.dp)
    ) {
        Column(modifier = Modifier.padding(CyberWeekSpacing.md.dp), verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xs.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(CyberWeekCorners.medium.dp)
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = PhosphorIcons.Duotone.Storefront,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xxs.dp), modifier = Modifier.weight(1f)) {
                Text(
                    if (catalog.loadError) "Partner information unavailable" else if (catalog.records.isEmpty()) "No verified partners listed" else "${catalog.records.size} verified partner organisations",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    if (catalog.loadError) "Please try opening the directory again." else if (catalog.records.isEmpty()) "The event source does not publish a partner directory." else catalog.records.take(3).joinToString("  ·  ") { it.name },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        TextButton(onClick = onViewAll, modifier = Modifier.align(Alignment.End)) { Text("View all partners") }
        }
    }
}
