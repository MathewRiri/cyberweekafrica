package com.cyberweekcompanion.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.feature.home.HomeScreen
import com.cyberweekcompanion.app.feature.agenda.AgendaScreen
import com.cyberweekcompanion.app.feature.networking.NetworkingScreen
import com.cyberweekcompanion.app.feature.exhibition.ExhibitionCentreFlow
import com.cyberweekcompanion.app.data.local.MyAgendaDatabase
import com.cyberweekcompanion.app.ui.navigation.AppBottomNavigation
import com.cyberweekcompanion.app.ui.navigation.AppDestination
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            CyberweekCompanionTheme {
                CyberWeekAppFoundation()
            }
        }
    }
}

@Composable
private fun CyberWeekAppFoundation() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = remember(context) { MyAgendaDatabase.get(context) }
    var selectedDestination by rememberSaveable { mutableStateOf(AppDestination.HOME.name) }
    var pendingAgendaSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var openSpeakerDirectory by rememberSaveable { mutableStateOf(false) }
    var openExhibition by rememberSaveable { mutableStateOf(false) }
    val destination = AppDestination.valueOf(selectedDestination)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AppBottomNavigation(
                selectedDestination = destination,
                onDestinationSelected = { selectedDestination = it.name; openExhibition = false }
            )
        }
    ) { contentPadding ->
        if (openExhibition && destination == AppDestination.HOME) {
            ExhibitionCentreFlow(
                database = database,
                onClose = { openExhibition = false },
                onOpenAgendaSession = { sessionId ->
                    pendingAgendaSessionId = sessionId
                    openExhibition = false
                    selectedDestination = AppDestination.AGENDA.name
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
        } else when (destination) {
            AppDestination.HOME -> HomeScreen(
                onNavigate = { selectedDestination = it.name },
                onOpenExhibition = { openExhibition = true },
                onOpenSpeakers = {
                    openSpeakerDirectory = true
                    selectedDestination = AppDestination.AGENDA.name
                },
                onOpenProgrammeSession = { sessionId ->
                    pendingAgendaSessionId = sessionId
                    selectedDestination = AppDestination.AGENDA.name
                },
                onUnavailableAction = { action ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("$action isn't available yet.")
                    }
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
            AppDestination.AGENDA -> AgendaScreen(
                onMessage = { message -> coroutineScope.launch { snackbarHostState.showSnackbar(message) } },
                initialSessionId = pendingAgendaSessionId,
                openSpeakerDirectoryOnStart = openSpeakerDirectory,
                onInitialNavigationConsumed = {
                    pendingAgendaSessionId = null
                    openSpeakerDirectory = false
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
            AppDestination.SOCIAL -> NetworkingScreen(
                database = database,
                onOpenAgendaSession = { sessionId ->
                    pendingAgendaSessionId = sessionId
                    selectedDestination = AppDestination.AGENDA.name
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
            else -> FoundationPlaceholder(
                destination = destination,
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
        }
    }
}

@Composable
private fun FoundationPlaceholder(destination: AppDestination, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 28.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "CW",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "CYBERWEEK AFRICA",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = if (destination == AppDestination.HOME) "Your event companion" else destination.label,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (destination == AppDestination.HOME) {
                "The CyberWeek Africa companion experience is being prepared."
            } else {
                "This section is being prepared."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, name = "CyberWeek foundation")
@Composable
private fun CyberWeekFoundationPreview() {
    CyberweekCompanionTheme {
        FoundationPlaceholder(AppDestination.HOME, Modifier.fillMaxSize())
    }
}
