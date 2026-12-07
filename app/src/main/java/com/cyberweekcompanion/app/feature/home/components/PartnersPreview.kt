package com.cyberweekcompanion.app.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.Storefront
import com.cyberweekcompanion.app.data.model.PartnerCatalog
import com.cyberweekcompanion.app.data.model.PartnerRecord
import com.cyberweekcompanion.app.ui.components.PrimaryButton
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

@Composable
fun PartnersPreview(catalog: PartnerCatalog, onViewAll: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xs.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val featured = selectHomePartners(catalog)
        when {
            catalog.loadError -> Text("Partner information is unavailable.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().padding(CyberWeekSpacing.md.dp))
            featured.isEmpty() -> Text("No verified partners are available.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().padding(CyberWeekSpacing.md.dp))
            else -> featured.forEach { PartnerEntry(it) }
        }
        PrimaryButton("View all partners", onViewAll, modifier = Modifier.widthIn(min = 220.dp, max = 320.dp).fillMaxWidth().testTag("home-view-all-partners"))
    }
}

internal fun selectHomePartners(catalog: PartnerCatalog): List<PartnerRecord> =
    if (catalog.loadError) emptyList() else catalog.records.take(3)

@Composable
private fun PartnerEntry(partner: PartnerRecord) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(CyberWeekCorners.large.dp)) {
        Row(modifier = Modifier.padding(CyberWeekSpacing.md.dp), horizontalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(40.dp), color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(CyberWeekCorners.medium.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(PhosphorIcons.Duotone.Storefront, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xxs.dp)) {
                Text(partner.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
