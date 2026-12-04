package com.cyberweekcompanion.app.feature.exhibition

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.Buildings
import com.adamglin.phosphoricons.duotone.Storefront
import com.cyberweekcompanion.app.data.local.*
import com.cyberweekcompanion.app.data.model.*
import com.cyberweekcompanion.app.ui.components.*
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing
import com.cyberweekcompanion.app.feature.onboarding.ContextualGuidance
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private enum class ExhibitionPage { HOME, DIRECTORY, JOURNEY, EXHIBITOR_DETAIL, STAMP_DETAIL }

@Composable
fun ExhibitionCentreFlow(
    database: MyAgendaDatabase,
    onClose: () -> Unit,
    onOpenAgendaSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dao = database.exhibition()
    val exhibitors by dao.observeExhibitors().collectAsState(initial = emptyList())
    val stamps by dao.observeStampCollection().collectAsState(initial = emptyList())
    var page by remember { mutableStateOf(ExhibitionPage.HOME) }
    var selectedExhibitorId by remember { mutableStateOf<String?>(null) }
    var selectedStampId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exhibitionSessions = remember(context) {
        AgendaProgramSource.load(context).filter { it.title.contains("exhibition", ignoreCase = true) }
            .sortedWith(compareBy({ it.date }, { it.start ?: LocalTime.MAX }, { it.sourcePage }))
    }
    val onHome = { page = ExhibitionPage.HOME }

    when (page) {
        ExhibitionPage.HOME -> ExhibitionHomeScreen(
            exhibitorCount = exhibitors.size,
            stampProgress = stampProgress(stamps.size, stamps.count { it.collectedAt != null }),
            agendaSessions = exhibitionSessions,
            onClose = onClose,
            onDirectory = { page = ExhibitionPage.DIRECTORY },
            onJourney = { page = ExhibitionPage.JOURNEY },
            onAgenda = onOpenAgendaSession,
            modifier = modifier
        )
        ExhibitionPage.DIRECTORY -> ExhibitorDirectoryScreen(
            exhibitors = exhibitors.map(ExhibitorEntity::toModel),
            onBack = onHome,
            onSelect = { selectedExhibitorId = it.id; page = ExhibitionPage.EXHIBITOR_DETAIL },
            modifier = modifier
        )
        ExhibitionPage.EXHIBITOR_DETAIL -> ExhibitorDetailScreen(
            exhibitor = exhibitors.firstOrNull { it.exhibitorId == selectedExhibitorId }?.toModel(),
            onBack = { page = ExhibitionPage.DIRECTORY },
            modifier = modifier
        )
        ExhibitionPage.JOURNEY -> ExhibitionStampJourneyScreen(
            stamps = stamps,
            onBack = onHome,
            onOpenStamp = { selectedStampId = it; page = ExhibitionPage.STAMP_DETAIL },
            existingStampIds = stamps.mapTo(mutableSetOf()) { it.stampId },
            onAddStamp = { label -> scope.launch { dao.addStamp(stampNote(label)) } },
            modifier = modifier
        )
        ExhibitionPage.STAMP_DETAIL -> ExhibitionStampDetailScreen(
            stamp = stamps.firstOrNull { it.stampId == selectedStampId },
            onBack = { page = ExhibitionPage.JOURNEY },
            onCollect = { id -> scope.launch { dao.markCollected(CollectedStampEntity(id, System.currentTimeMillis())) } },
            onUncollect = { id -> scope.launch { dao.markUncollected(id) } },
            onRemove = { id -> scope.launch { dao.removeStampFromHistory(id); dao.removeStamp(id); page = ExhibitionPage.JOURNEY } },
            modifier = modifier
        )
    }
}

@Composable
private fun ExhibitionHomeScreen(
    exhibitorCount: Int,
    stampProgress: StampProgress,
    agendaSessions: List<com.cyberweekcompanion.app.data.model.AgendaSession>,
    onClose: () -> Unit,
    onDirectory: () -> Unit,
    onJourney: () -> Unit,
    onAgenda: (String) -> Unit,
    modifier: Modifier
) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = CyberWeekSpacing.gutter.dp, vertical = CyberWeekSpacing.md.dp), verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.lg.dp)) {
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.Start)) { Text("←  Home") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("EXHIBITION CENTRE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("A closer look at the exhibition.", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Text("Explore the published exhibition information and keep a personal record of your stamp journey.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        ContextualGuidance("exhibition", "Exhibitor details are shown only when present in the supplied event materials. Stamp notes are personal and unverified.")
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(PhosphorIcons.Duotone.Buildings, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Text("Published exhibition details", style = MaterialTheme.typography.titleLarge)
                Text("The brochure names an exhibition and a VIP exhibition visit. It does not list exhibitors, categories, booth numbers, a dedicated exhibition location or an exhibition map.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        EventCard(title = "Exhibitor directory", description = if (exhibitorCount == 0) "No exhibitor organisations are named in the supplied source." else "$exhibitorCount published organisations", onClick = onDirectory, leadingContent = { Icon(PhosphorIcons.Duotone.Storefront, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary) })
        Surface(modifier = Modifier.fillMaxWidth().clickable(onClick = onJourney), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("MY EXHIBITION JOURNEY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("${stampProgress.collected} of ${stampProgress.total} personal stamp notes marked collected", style = MaterialTheme.typography.titleMedium)
                if (stampProgress.total > 0) LinearProgressIndicator(progress = { stampProgress.fraction }, modifier = Modifier.fillMaxWidth())
                Text("Local prototype · View collection", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("In the published programme", style = MaterialTheme.typography.titleLarge)
            agendaSessions.forEach { session ->
                EventCard(
                    title = session.title,
                    description = session.sourceAttribution.takeIf(String::isNotBlank),
                    timeLabel = "${session.date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH))} · ${session.publishedTime}",
                    onClick = { onAgenda(session.id) }
                )
            }
        }
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("About the stamp activity", style = MaterialTheme.typography.titleMedium)
                Text("Page 19 says to collect stamps from different vendors for a chance to win a laptop or tablet. It does not give the vendor list, required count, verification method or contest terms. This app does not manage the contest or promise a prize.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ExhibitorDirectoryScreen(exhibitors: List<Exhibitor>, onBack: () -> Unit, onSelect: (Exhibitor) -> Unit, modifier: Modifier) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val categories = remember(exhibitors) { exhibitors.mapNotNull { it.category?.takeIf(String::isNotBlank) }.distinct().sorted() }
    val filtered = remember(exhibitors, query, selectedCategory) { filterExhibitors(exhibitors, query, selectedCategory) }
    Column(modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
        TextButton(onClick = onBack) { Text("←  Exhibition Centre") }
        Text("Exhibitors", style = MaterialTheme.typography.headlineMedium)
        Text("Published organisation details only", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SearchField(query, { query = it }, placeholder = "Search exhibitors", modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
        if (categories.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip("All", selectedCategory == null, { selectedCategory = null })
            categories.forEach { category -> FilterChip(category, selectedCategory == category, { selectedCategory = category }) }
        }
        if (filtered.isEmpty()) {
            EmptyState(
                title = if (exhibitors.isEmpty()) "No exhibitor directory was published" else "No matching exhibitors",
                message = if (exhibitors.isEmpty()) "The supplied brochure does not name exhibitors or provide exhibitor categories, descriptions, booth numbers, websites or an exhibition map. Programme speaker and partner mentions are not treated as exhibitor listings." else "Try another name or category.",
                modifier = Modifier.weight(1f),
                icon = PhosphorIcons.Duotone.Buildings
            )
        } else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            filtered.forEach { exhibitor -> ExhibitorCard(exhibitor, onClick = { onSelect(exhibitor) }) }
        }
    }
}

@Composable
private fun ExhibitorCard(exhibitor: Exhibitor, onClick: () -> Unit) {
    EventCard(
        title = exhibitor.organisationName,
        description = listOfNotNull(exhibitor.description, exhibitor.category, exhibitor.boothNumber?.let { "Booth $it" }).joinToString(" · ").takeIf(String::isNotBlank),
        timeLabel = exhibitor.location,
        onClick = onClick,
        leadingContent = { Icon(PhosphorIcons.Duotone.Buildings, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary) }
    )
}

@Composable
private fun ExhibitorDetailScreen(exhibitor: Exhibitor?, onBack: () -> Unit, modifier: Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack) { Text("←  Exhibitors") }
        if (exhibitor != null) {
            Icon(PhosphorIcons.Duotone.Buildings, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Text(exhibitor.organisationName, style = MaterialTheme.typography.headlineMedium)
            exhibitor.description?.let { DetailValue("About", it) }
            exhibitor.category?.let { DetailValue("Category", it) }
            exhibitor.boothNumber?.let { DetailValue("Booth", it) }
            exhibitor.location?.let { DetailValue("Location", it) }
            exhibitor.website?.let { DetailValue("Website", it) }
        }
    }
}

@Composable
private fun ExhibitionStampJourneyScreen(stamps: List<ExhibitionStampRow>, onBack: () -> Unit, onOpenStamp: (String) -> Unit, existingStampIds: Set<String>, onAddStamp: (String) -> Unit, modifier: Modifier) {
    var adding by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("") }
    var validation by remember { mutableStateOf<String?>(null) }
    val collected = stamps.count { it.collectedAt != null }
    val progress = stampProgress(stamps.size, collected)
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("←  Exhibition Centre") }
        Text("My exhibition journey", style = MaterialTheme.typography.headlineMedium)
        Text("Personal prototype · not an official vendor-issued collection", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("Add a label from a physical vendor stamp you received, then mark it collected yourself. These notes are stored on this device and do not prove attendance or qualify you for a prize.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("COLLECTION PROGRESS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("${progress.collected} of ${progress.total} personal stamp notes", style = MaterialTheme.typography.titleLarge)
                if (progress.total > 0) LinearProgressIndicator(progress = { progress.fraction }, modifier = Modifier.fillMaxWidth())
                Text("This is a count of labels you entered, not an official event target.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        PrimaryButton("Add a stamp note", { adding = true; label = ""; validation = null }, modifier = Modifier.fillMaxWidth(), leadingIcon = PhosphorIcons.Duotone.Storefront)
        Text("To collect", style = MaterialTheme.typography.titleLarge)
        val uncollected = stamps.filter { it.collectedAt == null }
        if (uncollected.isEmpty()) Text("No uncollected stamp notes.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        uncollected.forEach { StampRowCard(it, onClick = { onOpenStamp(it.stampId) }) }
        Text("Collection history", style = MaterialTheme.typography.titleLarge)
        val history = stamps.filter { it.collectedAt != null }.sortedByDescending { it.collectedAt }
        if (history.isEmpty()) Text("Collected stamp notes will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        history.forEach { StampRowCard(it, onClick = { onOpenStamp(it.stampId) }) }
    }
    if (adding) AlertDialog(
        onDismissRequest = { adding = false },
        title = { Text("Add a personal stamp note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Enter the vendor name or label shown on a physical stamp you received. This does not create or verify an official stamp.", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(label, { label = it.take(80); validation = null }, label = { Text("Vendor or stamp label") }, singleLine = true)
                validation?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = { TextButton(onClick = {
            runCatching { stampNote(label) }.onSuccess { stamp ->
                if (stamp.stampId in existingStampIds) validation = "A note with this label is already in your collection."
                else { onAddStamp(label.trim()); adding = false }
            }.onFailure { validation = it.message }
        }) { Text("Add note") } },
        dismissButton = { TextButton(onClick = { adding = false }) { Text("Cancel") } }
    )
}

@Composable
private fun StampRowCard(stamp: ExhibitionStampRow, onClick: () -> Unit) {
    EventCard(
        title = stamp.label,
        description = if (stamp.collectedAt == null) "Not marked collected" else "Collected ${formatTime(stamp.collectedAt)} · recorded manually",
        locationLabel = "Personal prototype stamp",
        onClick = onClick,
        leadingContent = { Icon(PhosphorIcons.Duotone.Storefront, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary) }
    )
}

@Composable
private fun ExhibitionStampDetailScreen(stamp: ExhibitionStampRow?, onBack: () -> Unit, onCollect: (String) -> Unit, onUncollect: (String) -> Unit, onRemove: (String) -> Unit, modifier: Modifier) {
    var confirmRemove by remember { mutableStateOf(false) }
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("←  My exhibition journey") }
        if (stamp != null) {
            Icon(PhosphorIcons.Duotone.Storefront, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Text(stamp.label, style = MaterialTheme.typography.headlineMedium)
            DetailValue("Status", if (stamp.collectedAt == null) "Not marked collected" else "Marked collected manually")
            DetailValue("Added", formatTime(stamp.createdAt))
            stamp.collectedAt?.let { DetailValue("Collection history", formatTime(it)) }
            Text("A personal note only. It is not an official event-issued or attendance-verified stamp.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (stamp.collectedAt == null) PrimaryButton("Mark collected", { onCollect(stamp.stampId) }, modifier = Modifier.fillMaxWidth())
            else SecondaryButton("Mark uncollected", { onUncollect(stamp.stampId) }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { confirmRemove = true }) { Text("Remove stamp note", color = MaterialTheme.colorScheme.error) }
        }
    }
    if (confirmRemove) AlertDialog(onDismissRequest = { confirmRemove = false }, title = { Text("Remove this stamp note?") }, confirmButton = { TextButton(onClick = { stamp?.let { onRemove(it.stampId) } }) { Text("Remove") } }, dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text("Cancel") } })
}

@Composable
private fun DetailValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label.uppercase(Locale.ROOT), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun formatTime(time: Long): String = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(time))

