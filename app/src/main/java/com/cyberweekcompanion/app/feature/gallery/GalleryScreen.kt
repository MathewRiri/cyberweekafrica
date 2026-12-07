package com.cyberweekcompanion.app.feature.gallery

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.ui.components.PrimaryButton
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing

data class PhotoCollection(val day: Int, val url: String) {
    val label: String get() = "Day $day"
}

val cyberWeekPhotoCollections = listOf(
    PhotoCollection(1, "https://photos.app.goo.gl/AsvvWTWztTh4eS2s6"),
    PhotoCollection(2, "https://photos.app.goo.gl/4vZdPRLSYxPS815D6"),
    PhotoCollection(3, "https://photos.app.goo.gl/G3cfES6qs9MNtLXU8"),
    PhotoCollection(4, "https://photos.app.goo.gl/3QxgnuwWpukdXrUc6")
)

@Composable
fun GalleryScreen(
    onOpenCollection: (PhotoCollection) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("gallery-screen"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = CyberWeekSpacing.gutter.dp,
            vertical = CyberWeekSpacing.md.dp
        ),
        verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp)
    ) {
        item {
            Column {
                Text("Gallery", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Open a day photo collection in Google Photos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(cyberWeekPhotoCollections, key = PhotoCollection::day) { collection ->
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.fillMaxWidth().padding(CyberWeekSpacing.md.dp),
                    verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xs.dp)
                ) {
                    Text(collection.label, style = MaterialTheme.typography.titleMedium)
                    PrimaryButton(
                        text = "Open ${collection.label} photos",
                        onClick = { onOpenCollection(collection) },
                        modifier = Modifier.fillMaxWidth().testTag("gallery-open-day-${collection.day}")
                    )
                }
            }
        }
    }
}

fun openPhotoCollection(context: android.content.Context, collection: PhotoCollection): Boolean = try {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(collection.url)))
    true
} catch (_: ActivityNotFoundException) {
    false
}
