package com.cyberweekcompanion.app.feature.networking

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.activity.compose.BackHandler
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.compose.ui.graphics.asImageBitmap
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Duotone
import com.adamglin.phosphoricons.duotone.UsersThree
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Share
import com.adamglin.phosphoricons.regular.Copy
import com.adamglin.phosphoricons.regular.PencilSimple
import com.adamglin.phosphoricons.regular.QrCode
import com.adamglin.phosphoricons.regular.MagnifyingGlass
import com.adamglin.phosphoricons.regular.X
import com.cyberweekcompanion.app.data.local.ConnectionEntity
import com.cyberweekcompanion.app.data.local.MyAgendaDatabase
import com.cyberweekcompanion.app.data.local.NetworkingProfileEntity
import com.cyberweekcompanion.app.data.model.*
import com.cyberweekcompanion.app.ui.components.*
import com.cyberweekcompanion.app.ui.theme.CyberWeekPalette
import com.cyberweekcompanion.app.feature.onboarding.ContextualGuidance
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

private enum class NetworkPage { HOME, PROFILE, QR, SCAN, CONFIRM, CONNECTIONS, DETAIL }

@Composable
fun NetworkingScreen(database: MyAgendaDatabase, modifier: Modifier = Modifier) {
    val dao = database.networking()
    val profile by dao.observeProfile().collectAsState(initial = null)
    val connections by dao.observeConnections().collectAsState(initial = emptyList())
    var page by remember { mutableStateOf(NetworkPage.HOME) }
    var pendingProfile by remember { mutableStateOf<SharedNetworkingProfile?>(null) }
    var selectedConnection by remember { mutableStateOf<ConnectionEntity?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    when (page) {
        NetworkPage.HOME -> NetworkingHome(profile, connections,
            onProfile = { page = NetworkPage.PROFILE }, onQr = { page = NetworkPage.QR },
            onScan = { page = NetworkPage.SCAN }, onConnections = { page = NetworkPage.CONNECTIONS }, modifier = modifier)
        NetworkPage.PROFILE -> ProfileEditor(profile, onBack = { page = NetworkPage.HOME }, onSave = { model ->
            scope.launch { dao.saveProfile(model.toEntity()); page = NetworkPage.HOME }
        }, onDelete = { scope.launch { dao.deleteProfile(); dao.clearConnections(); page = NetworkPage.HOME } }, modifier = modifier)
        NetworkPage.QR -> MyQrScreen(profile?.toModel(), context, onBack = { page = NetworkPage.HOME }, onEdit = { page = NetworkPage.PROFILE }, modifier = modifier)
        NetworkPage.SCAN -> ScanQrScreen(onBack = { page = NetworkPage.HOME }, onDecoded = { result -> pendingProfile = result; page = NetworkPage.CONFIRM }, modifier = modifier)
        NetworkPage.CONFIRM -> ConnectionConfirmation(pendingProfile, connections.any { it.connectionId == pendingProfile?.stableId },
            onBack = { page = NetworkPage.SCAN }, onConfirm = { shared ->
                scope.launch { dao.addConnection(shared.toEntity()); pendingProfile = null; page = NetworkPage.CONNECTIONS }
            }, modifier = modifier)
        NetworkPage.CONNECTIONS -> ConnectionsScreen(connections, onBack = { page = NetworkPage.HOME }, onSelect = { selectedConnection = it; page = NetworkPage.DETAIL }, onRemove = { id -> scope.launch { dao.removeConnection(id) } }, modifier = modifier)
        NetworkPage.DETAIL -> ConnectionDetail(selectedConnection, onBack = { page = NetworkPage.CONNECTIONS }, onRemove = { id -> scope.launch { dao.removeConnection(id); page = NetworkPage.CONNECTIONS } }, modifier = modifier)
    }
}

@Composable
private fun NetworkingHome(profile: NetworkingProfileEntity?, connections: List<ConnectionEntity>, onProfile: () -> Unit, onQr: () -> Unit, onScan: () -> Unit, onConnections: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val savedProfile = remember(profile) { profile?.toModel() }
    val qrBitmap = remember(savedProfile) { savedProfile?.let { runCatching { makeQr(NetworkingQrPayload.encode(it), CyberWeekPalette.Primary.toArgb()) }.getOrNull() } }
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        ContextualGuidance("networking", "Your profile stays on this device. Review which fields are public before sharing your QR.")
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("MY NETWORKING QR", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                if (profile == null) {
                    Text("Create a local profile to make your QR code.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PrimaryButton("Create profile", onProfile, modifier = Modifier.fillMaxWidth())
                } else if (qrBitmap == null) {
                    Text("This profile cannot fit in a QR code. Shorten fields or choose fewer public details.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SecondaryButton("Edit profile", onProfile, modifier = Modifier.fillMaxWidth())
                } else {
                    Text("Let another attendee scan this code to review your shared profile.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.background) {
                        androidx.compose.foundation.Image(qrBitmap.asImageBitmap(), contentDescription = "Networking QR code for ${profile.fullName}", modifier = Modifier.padding(12.dp).sizeIn(maxWidth = 280.dp, maxHeight = 280.dp).fillMaxWidth())
                    }
                    Text(profile.fullName, style = MaterialTheme.typography.titleLarge)
                    NetworkingActions(
                        onShareQr = { shareQr(context, qrBitmap) },
                        onCopyProfile = { copyShareableProfile(context, savedProfile!!) },
                        onEditProfile = onProfile,
                        onQrDetails = onQr
                    )
                }
            }
        }
        PrimaryButton("Scan to connect", onScan, modifier = Modifier.fillMaxWidth(), leadingIcon = PhosphorIcons.Duotone.UsersThree)
        Row(Modifier.fillMaxWidth().clickable(onClick = onConnections).padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("My connections", style = MaterialTheme.typography.titleLarge)
                Text(listOfNotNull(profile?.fullName, "${connections.size} saved on this device").joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(connections.size.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
        if (connections.isNotEmpty()) {
            Text("RECENTLY CONNECTED", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            connections.take(3).forEach { ConnectionRow(it, onClick = onConnections) }
        }
    }
}

@Composable
internal fun NetworkingActions(
    onShareQr: () -> Unit,
    onCopyProfile: () -> Unit,
    onEditProfile: () -> Unit,
    onQrDetails: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        NetworkingActionIcon(PhosphorIcons.Regular.Share, "Share QR", onShareQr)
        NetworkingActionIcon(PhosphorIcons.Regular.Copy, "Copy profile", onCopyProfile)
        NetworkingActionIcon(PhosphorIcons.Regular.PencilSimple, "Edit profile", onEditProfile)
        NetworkingActionIcon(PhosphorIcons.Regular.QrCode, "QR details", onQrDetails)
    }
}

@Composable
private fun NetworkingActionIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        IconButton(imageVector = icon, contentDescription = label, onClick = onClick)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable
internal fun ProfileEditor(existing: NetworkingProfileEntity?, onBack: () -> Unit, onSave: (NetworkingProfile) -> Unit, onDelete: () -> Unit, modifier: Modifier, backLabel: String = "Networking", allowDelete: Boolean = true, allowBack: Boolean = true, requiredForFirstUse: Boolean = false) {
    BackHandler(enabled = !allowBack) { }
    var confirmDelete by remember { mutableStateOf(false) }
    var name by remember(existing) { mutableStateOf(existing?.fullName.orEmpty()) }
    var title by remember(existing) { mutableStateOf(existing?.professionalTitle.orEmpty()) }
    var organisation by remember(existing) { mutableStateOf(existing?.organisation.orEmpty()) }
    var interests by remember(existing) { mutableStateOf(existing?.interests.orEmpty()) }
    var introduction by remember(existing) { mutableStateOf(existing?.introduction.orEmpty()) }
    var email by remember(existing) { mutableStateOf(existing?.email.orEmpty()) }
    var website by remember(existing) { mutableStateOf(existing?.website.orEmpty()) }
    val knownFields = listOf("fullName", "professionalTitle", "organisation", "interests", "introduction", "email", "website")
    val labels = listOf("Name", "Professional title", "Organisation", "Professional interests", "Short introduction", "Professional email", "Website or LinkedIn URL")
    val values = listOf(name, title, organisation, interests, introduction, email, website)
    val setters: List<(String) -> Unit> = listOf({ name = it }, { title = it }, { organisation = it }, { interests = it }, { introduction = it }, { email = it }, { website = it })
    val originalPublic = remember(existing) { existing?.publicFields?.split(',')?.toSet() ?: setOf("fullName") }
    val publicFields = remember(existing) { mutableStateListOf<String>().apply { addAll(originalPublic) } }
    val emailInvalid = email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    val urlInvalid = website.isNotBlank() && runCatching { java.net.URI(website).let { it.scheme !in setOf("http", "https") || it.host.isNullOrBlank() } }.getOrDefault(true)
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (allowBack) TextButton(onClick = onBack) { Text("←  Back to $backLabel") }
        Text(if (requiredForFirstUse) "Create your attendee profile" else if (existing == null) "Your networking profile" else "Edit your profile", style = MaterialTheme.typography.headlineMedium)
        if (requiredForFirstUse) Text("Create a local profile to continue. Only your name is required; this profile is stored on this device and is not a verified identity.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Only the fields you mark as public are included in your QR code. Name is always shown.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        values.forEachIndexed { index, value ->
            OutlinedTextField(value, setters[index], label = { Text(labels[index] + if (index == 0) " *" else "") }, modifier = Modifier.fillMaxWidth(), minLines = if (index == 4) 3 else 1, isError = (index == 5 && emailInvalid) || (index == 6 && urlInvalid) || value.length > 1000, supportingText = { if (value.length > 1000) Text("Keep this field to 1000 characters or fewer.") }, keyboardOptions = if (index == 5) KeyboardOptions(keyboardType = KeyboardType.Email) else if (index == 6) KeyboardOptions(keyboardType = KeyboardType.Uri) else KeyboardOptions.Default)
            if ((index == 5 && emailInvalid) || (index == 6 && urlInvalid)) Text(if (index == 5) "Enter a valid email address." else "Use a complete http or https URL.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = knownFields[index] in publicFields, enabled = index != 0, onCheckedChange = { checked -> if (checked) publicFields.add(knownFields[index]) else publicFields.remove(knownFields[index]) })
                Text(if (index == 0) "Public in QR (required)" else "Include in QR", style = MaterialTheme.typography.bodyMedium)
            }
        }
        PrimaryButton("Save profile", { if (name.isNotBlank() && name.length <= 120 && values.none { it.length > 1000 } && !emailInvalid && !urlInvalid) onSave(NetworkingProfile(name, title, organisation, interests, introduction, email, website, publicFields.toSet())) }, modifier = Modifier.fillMaxWidth(), enabled = name.isNotBlank() && name.length <= 120 && values.none { it.length > 1000 } && !emailInvalid && !urlInvalid)
        if (existing != null && allowDelete) TextButton(onClick = { confirmDelete = true }) { Text("Delete profile and all local connections", color = MaterialTheme.colorScheme.error) }
        Text("Optional fields stay private unless you select them. Sharing is your choice.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Delete your profile?") }, text = { Text("Your local profile and all saved connections will be removed from this device.") }, confirmButton = { TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } })
}

@Composable
internal fun MyQrScreen(profile: NetworkingProfile?, context: Context, onBack: () -> Unit, onEdit: () -> Unit, modifier: Modifier, backLabel: String = "Networking") {
    val bitmap = remember(profile) { profile?.let { makeQr(NetworkingQrPayload.encode(it), CyberWeekPalette.Primary.toArgb()) } }
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) { Text("←  Back to $backLabel") }
        Text("Your networking QR", style = MaterialTheme.typography.headlineMedium)
        if (profile == null || bitmap == null) {
            Text("Create a profile before making a QR code.")
            PrimaryButton("Create profile", onEdit)
        } else {
            Text("Let another attendee scan this code. It contains only the profile fields you marked as public.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                androidx.compose.foundation.Image(bitmap.asImageBitmap(), contentDescription = "Networking profile QR code", modifier = Modifier.padding(18.dp).size(260.dp))
            }
            Text(profile.fullName, style = MaterialTheme.typography.titleLarge)
            PrimaryButton("Share QR image", { shareQr(context, bitmap) }, modifier = Modifier.fillMaxWidth())
            SecondaryButton("Copy shareable profile", { val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager; clip.setPrimaryClip(android.content.ClipData.newPlainText("Networking profile", NetworkingQrPayload.encode(profile))); android.widget.Toast.makeText(context, "Shareable profile copied", android.widget.Toast.LENGTH_SHORT).show() }, modifier = Modifier.fillMaxWidth())
        }
    }
}

private fun makeQr(payload: String, foreground: Int): Bitmap {
    val matrix = MultiFormatWriter().encode(payload, BarcodeFormat.QR_CODE, 720, 720)
    return Bitmap.createBitmap(720, 720, Bitmap.Config.ARGB_8888).apply {
        for (x in 0 until 720) for (y in 0 until 720) setPixel(x, y, if (matrix[x, y]) foreground else AndroidColor.rgb(251, 248, 242))
    }
}

private fun copyShareableProfile(context: Context, profile: NetworkingProfile) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Networking profile", NetworkingQrPayload.encode(profile)))
    android.widget.Toast.makeText(context, "Shareable profile copied", android.widget.Toast.LENGTH_SHORT).show()
}

private fun shareQr(context: Context, bitmap: Bitmap) {
    val directory = File(context.cacheDir, "networking").apply { mkdirs() }
    val file = File(directory, "my-networking-qr.png")
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.networking.files", file)
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }, "Share networking QR"))
}

internal fun filterAndSortConnections(connections: List<ConnectionEntity>, query: String): List<ConnectionEntity> =
    connections.filter { connection ->
        listOf(connection.fullName, connection.organisation, connection.interests, connection.professionalTitle)
            .any { it.contains(query.trim(), ignoreCase = true) }
    }.sortedByDescending { it.connectedAt }

@Composable
private fun ConnectionRow(connection: ConnectionEntity, onClick: () -> Unit, onRemove: (() -> Unit)? = null) {
    val initials = connection.fullName.trim().split(Regex("\\s+")).filter(String::isNotBlank).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    Surface(Modifier.fillMaxWidth().clickable(onClick = onClick), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp), tonalElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(Modifier.size(48.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface) {
                Box(contentAlignment = Alignment.Center) { Text(initials.ifBlank { "?" }, style = MaterialTheme.typography.titleSmall) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(connection.fullName, style = MaterialTheme.typography.titleMedium)
                listOf(connection.professionalTitle, connection.organisation).filter(String::isNotBlank).takeIf { it.isNotEmpty() }?.let { Text(it.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Text("Connected ${java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(connection.connectedAt))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onRemove != null) TextButton(onClick = onRemove, modifier = Modifier.heightIn(min = 48.dp)) { Text("Remove") }
        }
    }
}

@Composable
internal fun ConnectionsScreen(connections: List<ConnectionEntity>, onBack: () -> Unit, onSelect: (ConnectionEntity) -> Unit, onRemove: (String) -> Unit, modifier: Modifier) {
    var query by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }
    Column(modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("←  Back to Networking") }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("My connections", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            IconButton(
                imageVector = if (searchExpanded) PhosphorIcons.Regular.X else PhosphorIcons.Regular.MagnifyingGlass,
                contentDescription = if (searchExpanded) "Close search" else "Search connections",
                onClick = {
                    searchExpanded = !searchExpanded
                    if (!searchExpanded) query = ""
                }
            )
        }
        if (searchExpanded) SearchField(query, { query = it }, placeholder = "Search name, title, organisation or interest", modifier = Modifier.padding(vertical = 8.dp).testTag("connections-search-field"), leadingIcon = PhosphorIcons.Regular.MagnifyingGlass, trailingIcon = if (query.isNotEmpty()) PhosphorIcons.Regular.X else null, onTrailingIconClick = { query = "" })
        val filtered = filterAndSortConnections(connections, query)
        if (filtered.isEmpty()) EmptyState(if (connections.isEmpty()) "No connections yet" else "No matching connections", if (connections.isEmpty()) "Scan an attendee's networking QR and confirm before saving. Connections stay on this device." else "Try another name, title, organisation or interest.", modifier = Modifier.weight(1f))
        else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(filtered, key = { it.connectionId }) { connection -> ConnectionRow(connection, onClick = { onSelect(connection) }, onRemove = { onRemove(connection.connectionId) }) }
        }
    }
}
@Composable
private fun ConnectionDetail(connection: ConnectionEntity?, onBack: () -> Unit, onRemove: (String) -> Unit, modifier: Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("←  Back to My connections") }
        if (connection != null) {
            Text(connection.fullName, style = MaterialTheme.typography.headlineMedium)
            listOf("Professional title" to connection.professionalTitle, "Organisation" to connection.organisation, "Interests" to connection.interests, "Introduction" to connection.introduction, "Email" to connection.email, "Website" to connection.website).filter { it.second.isNotBlank() }.forEach { (label, value) ->
                Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
            Text("Connected ${java.text.SimpleDateFormat("d MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(connection.connectedAt))}", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { onRemove(connection.connectionId) }) { Text("Remove connection", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun ConnectionConfirmation(profile: SharedNetworkingProfile?, duplicate: Boolean, onBack: () -> Unit, onConfirm: (SharedNetworkingProfile) -> Unit, modifier: Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("←  Back to Scan") }
        Text("Review this profile", style = MaterialTheme.typography.headlineMedium)
        Text("Nothing is saved until you confirm.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (profile != null) {
            Text(profile.fullName, style = MaterialTheme.typography.titleLarge)
            listOf(profile.professionalTitle, profile.organisation, profile.interests, profile.introduction, profile.email, profile.website).filter(String::isNotBlank).forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
            if (duplicate) Text("This profile is already in your connections.", color = MaterialTheme.colorScheme.error)
            PrimaryButton(if (duplicate) "Already connected" else "Save connection", { onConfirm(profile) }, modifier = Modifier.fillMaxWidth(), enabled = !duplicate)
        }
    }
}

