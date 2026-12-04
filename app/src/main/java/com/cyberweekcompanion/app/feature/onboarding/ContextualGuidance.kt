package com.cyberweekcompanion.app.feature.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.data.local.OnboardingRepository

@Composable
fun ContextualGuidance(feature: String, message: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { OnboardingRepository.get(context) }
    val state by repository.state.collectAsState()
    if (feature !in state.dismissedGuidance) {
        Surface(modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(message, Modifier.weight(1f).padding(vertical = 8.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { repository.dismissGuidance(feature) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Got it") }
            }
        }
    }
}
