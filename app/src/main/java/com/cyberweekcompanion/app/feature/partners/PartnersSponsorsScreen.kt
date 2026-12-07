package com.cyberweekcompanion.app.feature.partners

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.Storefront
import com.cyberweekcompanion.app.data.model.PartnerCatalog
import com.cyberweekcompanion.app.data.model.PartnerRecord
import com.cyberweekcompanion.app.data.model.filterPartnerRecords
import com.cyberweekcompanion.app.ui.components.*
import java.util.Locale

private enum class PartnersPage { DIRECTORY, DETAIL }

@Composable
fun PartnersSponsorsFlow(catalog: PartnerCatalog, onClose: () -> Unit, modifier: Modifier = Modifier) {
    var page by remember { mutableStateOf(PartnersPage.DIRECTORY) }
    var selectedPartnerId by remember { mutableStateOf<String?>(null) }
    when (page) {
        PartnersPage.DIRECTORY -> PartnersDirectoryScreen(
            catalog = catalog,
            onClose = onClose,
            onSelect = { partner -> selectedPartnerId = partner.id; page = PartnersPage.DETAIL },
            modifier = modifier
        )
        PartnersPage.DETAIL -> PartnerDetailScreen(
            partner = catalog.records.firstOrNull { it.id == selectedPartnerId },
            onBack = { page = PartnersPage.DIRECTORY },
            modifier = modifier
        )
    }
}

@Composable
private fun PartnersDirectoryScreen(catalog: PartnerCatalog, onClose: () -> Unit, onSelect: (PartnerRecord) -> Unit, modifier: Modifier) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val categories = remember(catalog.records) { catalog.records.map { it.category }.distinct().sorted() }
    val filtered = remember(catalog.records, query, selectedCategory) {
        filterPartnerRecords(catalog.records, query, selectedCategory)
    }
    Column(modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.Start)) { Text("←  Back to Home") }
        Text("Partners & Sponsors", style = MaterialTheme.typography.headlineMedium)
        Text("Organisations named in the CyberWeek Africa source.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SearchField(query, { query = it }, placeholder = "Search organisations", modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
        if (categories.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip("All", selectedCategory == null, { selectedCategory = null })
            categories.forEach { category -> FilterChip(category, selectedCategory == category, { selectedCategory = category }) }
        }
        when {
            catalog.loadError -> ErrorState(
                title = "Partner information is unavailable",
                message = "The bundled partner directory could not be read.",
                modifier = Modifier.weight(1f)
            )
            filtered.isEmpty() -> EmptyState(
                title = if (catalog.records.isEmpty()) "No partners or sponsors are listed" else "No matching organisations",
                message = if (catalog.records.isEmpty()) "No verified organisations were supplied for this directory." else "Try another name or category.",
                modifier = Modifier.weight(1f),
                icon = PhosphorIcons.Duotone.Storefront
            )
            else -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filtered.forEach { partner -> PartnerCard(partner) { onSelect(partner) } }
            }
        }
    }
}

@Composable
private fun PartnerCard(partner: PartnerRecord, onClick: () -> Unit) {
    EventCard(
        title = partner.name,
        description = listOfNotNull(partner.description, partner.category).joinToString(" · "),
        timeLabel = partner.sourceNote,
        onClick = onClick,
        leadingContent = {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(PhosphorIcons.Duotone.Storefront, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    )
}

@Composable
private fun PartnerDetailScreen(partner: PartnerRecord?, onBack: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) { Text("←  Back to Partners & Sponsors") }
        if (partner != null) {
            Icon(PhosphorIcons.Duotone.Storefront, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Text(partner.name, style = MaterialTheme.typography.headlineMedium)
            Text(partner.category.uppercase(Locale.ROOT), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            partner.description?.let { PartnerDetailValue("About", it) }
            if (partner.description == null) PartnerDetailValue("Description", "No complete description is available in the supplied source.")
            PartnerDetailValue("Source", partner.sourcePages.distinct().joinToString(", ") { "Page $it" })
            partner.sourceNote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            partner.website?.let { url ->
                TextButton(onClick = { openVerifiedWebLink(context, url) }) { Text("Visit official website") }
            }
            partner.socialLinks.forEach { social -> TextButton(onClick = { openVerifiedWebLink(context, social.url) }) { Text(social.label) } }
            if (partner.website == null && partner.socialLinks.isEmpty()) {
                Text("No official website or social account was supplied for this organisation.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PartnerDetailValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label.uppercase(Locale.ROOT), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun openVerifiedWebLink(context: Context, rawUrl: String) {
    val candidate = if ("://" in rawUrl) rawUrl else "https://$rawUrl"
    val uri = runCatching { Uri.parse(candidate) }.getOrNull() ?: return
    if (uri.scheme !in setOf("https", "http") || uri.host.isNullOrBlank()) return
    runCatching {
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_VIEW, uri), "Open partner link"))
    }.onFailure { if (it is ActivityNotFoundException) android.widget.Toast.makeText(context, "No app is available to open this link.", android.widget.Toast.LENGTH_SHORT).show() }
}
