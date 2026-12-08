package com.cyberweekcompanion.app.feature.venue

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.ui.components.PrimaryButton

object KiccVenueMap {
    const val VENUE_NAME = "KICC Amphitheatre"
    const val VERIFIED_ADDRESS = "Harambee Avenue, Nairobi, Kenya"
    const val MAPS_SEARCH_URL = "https://www.google.com/maps/search/?api=1&query=KICC%20Amphitheatre%2C%20Harambee%20Avenue%2C%20Nairobi%2C%20Kenya"

    fun intent(): Intent = Intent(Intent.ACTION_VIEW, Uri.parse(MAPS_SEARCH_URL))
}

@Composable
fun VenueMapScreen(onOpenMaps: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(KiccVenueMap.VENUE_NAME, style = MaterialTheme.typography.headlineMedium)
        Text(KiccVenueMap.VERIFIED_ADDRESS, style = MaterialTheme.typography.bodyLarge)
        Text(
            "Open a map search for the verified venue. The event brochure does not provide directions or a floor plan.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        PrimaryButton("Open venue in Maps", onOpenMaps, modifier = Modifier.fillMaxWidth())
    }
}
