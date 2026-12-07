package com.cyberweekcompanion.app.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.R
import com.cyberweekcompanion.app.data.model.CyberWeekEventIdentity
import com.cyberweekcompanion.app.ui.components.PrimaryButton

@Composable
fun OnboardingScreen(onFinish: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().testTag("splash-screen")) {
        Image(
            painter = painterResource(R.drawable.splash_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().testTag("splash-background")
        )
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(1.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                Image(painterResource(R.drawable.cyberweek_africa_logo), contentDescription = "CyberWeek Africa logo", modifier = Modifier.padding(8.dp).size(176.dp))
            }
            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("splash-get-started"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
            ) {
                Text("Get Started", style = MaterialTheme.typography.labelLarge, color = Color.Black)
            }
        }
    }
}

@Composable
fun ProfileIntroductionScreen(onCreate: () -> Unit, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler { onSkip() }
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("A profile, if you want one", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        Text("Add a display name and, if useful, your organisation or professional role. You choose which details can appear in a networking QR. The profile stays on this device and is not a verified identity.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        PrimaryButton("Set up my profile", onCreate, modifier = Modifier.fillMaxWidth())
        TextButton(onClick = onSkip, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Skip for now") }
    }
}

@Composable
fun NotificationEducationScreen(onReviewSettings: () -> Unit, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler { onSkip() }
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Keep your saved sessions in reach", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))
        Text("Local notifications can remind you before a saved session. Choose your sessions and reminder lead time in Notifications. Android may ask for permission when you turn notifications on.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text("You can skip this and change the preference later. Camera access is used only to scan an attendee networking QR and is requested when you start a scan.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        PrimaryButton("Review notification settings", onReviewSettings, modifier = Modifier.fillMaxWidth())
        TextButton(onClick = onSkip, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Not now") }
    }
}

@Composable
fun AboutCyberWeekScreen(appVersion: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) { Text("←  Back") }
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Image(painterResource(R.drawable.cyberweek_africa_logo), "CyberWeek Africa logo", Modifier.padding(8.dp).size(140.dp))
        }
        Text("CyberWeek Africa Companion", style = MaterialTheme.typography.headlineMedium)
        Text("A local event companion for browsing published event information, planning sessions and connecting with attendees by choice.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("CYBERWEEK AFRICA ${CyberWeekEventIdentity.YEAR}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("${CyberWeekEventIdentity.DATES} · Theme: ${CyberWeekEventIdentity.THEME}", style = MaterialTheme.typography.bodyMedium)
        Text("App version $appVersion", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("No privacy policy or terms link has been supplied for this app. The app has no account backend; attendee profile and connection data are stored locally on this device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
