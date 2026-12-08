package com.cyberweekcompanion.app.feature.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.ui.components.EmptyState

@Composable
fun ChatRoomScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Messages", style = MaterialTheme.typography.headlineMedium)
        EmptyState(
            title = "Chat is not connected yet",
            message = "This app has no verified sign-in and secure messaging setup, so messages cannot be sent to attendees yet.",
            modifier = Modifier
        )
    }
}
