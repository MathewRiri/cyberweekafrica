package com.cyberweekcompanion.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.ArrowLeft
import com.adamglin.phosphoricons.regular.List
import com.cyberweekcompanion.app.feature.home.HomeScreen
import com.cyberweekcompanion.app.feature.chat.ChatRoomScreen
import com.cyberweekcompanion.app.feature.venue.KiccVenueMap
import com.cyberweekcompanion.app.feature.venue.VenueMapScreen
import com.cyberweekcompanion.app.feature.agenda.AgendaScreen
import com.cyberweekcompanion.app.feature.networking.NetworkingScreen
import com.cyberweekcompanion.app.feature.exhibition.ExhibitionCentreFlow
import com.cyberweekcompanion.app.data.local.MyAgendaDatabase
import com.cyberweekcompanion.app.data.local.PartnerCatalogSource
import com.cyberweekcompanion.app.data.local.NotificationRepository
import com.cyberweekcompanion.app.data.local.LocalReminderScheduler
import com.cyberweekcompanion.app.data.local.ThemePreferenceRepository
import com.cyberweekcompanion.app.data.local.OnboardingRepository
import com.cyberweekcompanion.app.feature.account.AccountScreen
import com.cyberweekcompanion.app.feature.notifications.NotificationsScreen
import com.cyberweekcompanion.app.feature.gallery.GalleryScreen
import com.cyberweekcompanion.app.feature.gallery.openPhotoCollection
import com.cyberweekcompanion.app.feature.assistant.QuestionsScreen
import com.cyberweekcompanion.app.feature.assistant.AssistantActionType
import com.cyberweekcompanion.app.feature.partners.PartnersSponsorsFlow
import com.cyberweekcompanion.app.feature.navigation.DrawerDestination
import com.cyberweekcompanion.app.feature.navigation.GlobalNavigationDrawer
import com.cyberweekcompanion.app.feature.onboarding.AboutCyberWeekScreen
import com.cyberweekcompanion.app.feature.onboarding.NotificationEducationScreen
import com.cyberweekcompanion.app.feature.onboarding.OnboardingScreen
import com.cyberweekcompanion.app.feature.onboarding.ProfileIntroductionScreen
import com.cyberweekcompanion.app.feature.networking.ProfileEditor
import com.cyberweekcompanion.app.data.model.toEntity
import com.cyberweekcompanion.app.data.model.shouldOfferProfileIntroduction
import com.cyberweekcompanion.app.data.model.shouldRequireInitialProfile
import com.cyberweekcompanion.app.ui.navigation.AppBottomNavigation
import com.cyberweekcompanion.app.ui.navigation.AppDestination
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    private val notificationSessionId = androidx.compose.runtime.mutableStateOf<String?>(null)
    private val notificationTapToken = androidx.compose.runtime.mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationSessionId.value = intent.getStringExtra(LocalReminderScheduler.EXTRA_SESSION_ID)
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
            val context = LocalContext.current
            val themePreferences = remember(context) { ThemePreferenceRepository.get(context) }
            val onboardingRepository = remember(context) { OnboardingRepository.get(context) }
            val themeMode by themePreferences.mode.collectAsState()
            CyberweekCompanionTheme(themeMode) {
                CyberWeekAppFoundation(themePreferences, onboardingRepository, notificationSessionId.value, notificationTapToken.intValue)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        notificationSessionId.value = intent.getStringExtra(LocalReminderScheduler.EXTRA_SESSION_ID)
        notificationTapToken.intValue++
    }
}

@Composable
private fun CyberWeekAppFoundation(themePreferences: ThemePreferenceRepository, onboardingRepository: OnboardingRepository, initialNotificationSessionId: String? = null, notificationTapToken: Int = 0) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = remember(context) { MyAgendaDatabase.get(context) }
    val partnerCatalog = remember(context) { PartnerCatalogSource.load(context) }
    val notificationRepository = remember(context) { NotificationRepository.get(context) }
    val notificationState by notificationRepository.state.collectAsState()
    val onboardingState by onboardingRepository.state.collectAsState()
    val attendeeProfileState by database.networking().observeProfile().map { profile -> profile to true }.collectAsState(initial = null)
    val attendeeProfile = attendeeProfileState?.first
    var editProfileIntroduction by rememberSaveable { mutableStateOf(false) }
    var openNotificationSettingsFromEducation by rememberSaveable { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val installInfo = remember(context) { context.packageManager.getPackageInfo(context.packageName, 0) }
    LaunchedEffect(onboardingRepository, installInfo.firstInstallTime, installInfo.lastUpdateTime) {
        onboardingRepository.evaluateFirstStartup(installInfo.firstInstallTime, installInfo.lastUpdateTime)
    }
    LaunchedEffect(attendeeProfile, onboardingState.shouldShowProfileIntroduction) {
        if (attendeeProfile != null && onboardingState.shouldShowProfileIntroduction) onboardingRepository.completeProfileIntroduction()
    }

    if (!onboardingState.startupEvaluated || attendeeProfileState == null) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {}
        return
    }
    if (onboardingState.shouldShowOnboarding) {
        OnboardingScreen(
            onFinish = onboardingRepository::completeOnboarding,
            modifier = Modifier.fillMaxSize()
        )
        return
    }
    if (onboardingState.shouldRequireInitialProfile(profileExists = attendeeProfile != null)) {
        ProfileEditor(
            existing = null,
            onBack = {},
            onSave = { profile -> coroutineScope.launch {
                database.networking().saveProfile(profile.toEntity())
                onboardingRepository.completeProfileIntroduction()
            } },
            onDelete = {},
            modifier = Modifier.fillMaxSize(),
            backLabel = "",
            allowDelete = false,
            allowBack = false,
            requiredForFirstUse = true
        )
        return
    }
    if (onboardingState.shouldOfferProfileIntroduction(profileExists = attendeeProfile != null)) {
        if (editProfileIntroduction) {
            ProfileEditor(
                existing = null,
                onBack = { editProfileIntroduction = false },
                onSave = { profile -> coroutineScope.launch { database.networking().saveProfile(profile.toEntity()); onboardingRepository.completeProfileIntroduction() } },
                onDelete = {},
                modifier = Modifier.fillMaxSize(),
                backLabel = "Introduction",
                allowDelete = false
            )
        } else {
            ProfileIntroductionScreen(
                onCreate = { editProfileIntroduction = true },
                onSkip = onboardingRepository::skipProfileIntroduction,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }
    if (onboardingState.shouldShowNotificationEducation) {
        NotificationEducationScreen(
            onReviewSettings = { onboardingRepository.markNotificationEducationShown(); openNotificationSettingsFromEducation = true },
            onSkip = onboardingRepository::markNotificationEducationShown,
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    var selectedDestination by rememberSaveable { mutableStateOf(AppDestination.HOME.name) }
    var pendingAgendaSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingSpeakerId by rememberSaveable { mutableStateOf<String?>(null) }
    var openSpeakerDirectory by rememberSaveable { mutableStateOf(false) }
    var openExhibition by rememberSaveable { mutableStateOf(false) }
    var openPartners by rememberSaveable { mutableStateOf(false) }
    var openNotifications by rememberSaveable { mutableStateOf(false) }
    var openAccount by rememberSaveable { mutableStateOf(false) }
    var openAccountSettings by rememberSaveable { mutableStateOf(false) }
    var openAbout by rememberSaveable { mutableStateOf(false) }
    var openVenueMap by rememberSaveable { mutableStateOf(false) }
    var notificationEntryConsumed by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = openVenueMap) { openVenueMap = false }
    val destination = AppDestination.entries.firstOrNull { it.name == selectedDestination } ?: AppDestination.QUESTIONS
    LaunchedEffect(selectedDestination) {
        if (AppDestination.entries.none { it.name == selectedDestination }) selectedDestination = AppDestination.QUESTIONS.name
    }
    val snackbarHostState = remember { SnackbarHostState() }

    if (openNotificationSettingsFromEducation && !notificationEntryConsumed) {
        openNotifications = true
        openNotificationSettingsFromEducation = false
        notificationEntryConsumed = true
    }

    LaunchedEffect(database, context) { LocalReminderScheduler.reconcile(context) }
    LaunchedEffect(initialNotificationSessionId, notificationTapToken) {
        if (initialNotificationSessionId != null) {
            pendingAgendaSessionId = initialNotificationSessionId
            selectedDestination = AppDestination.AGENDA.name
            openNotifications = false
        }
    }

    GlobalNavigationDrawer(
        unreadCount = notificationState.unreadCount,
        onDestinationSelected = { menuDestination ->
            openExhibition = false
            openPartners = false
            openNotifications = false
            openAccount = false
            openAccountSettings = false
            openAbout = false
            openVenueMap = false
            openSpeakerDirectory = false
            pendingAgendaSessionId = null
            pendingSpeakerId = null
            when (menuDestination) {
                DrawerDestination.ACCOUNT -> { selectedDestination = AppDestination.HOME.name; openAccount = true }
                DrawerDestination.NOTIFICATIONS -> { selectedDestination = AppDestination.HOME.name; openNotifications = true }
                DrawerDestination.SPEAKERS -> { openSpeakerDirectory = true; selectedDestination = AppDestination.AGENDA.name }
                DrawerDestination.PARTNERS -> { selectedDestination = AppDestination.HOME.name; openPartners = true }
                DrawerDestination.EXHIBITION -> { selectedDestination = AppDestination.HOME.name; openExhibition = true }
                DrawerDestination.NETWORKING -> selectedDestination = AppDestination.SOCIAL.name
                DrawerDestination.GALLERY -> selectedDestination = AppDestination.GALLERY.name
                DrawerDestination.VENUE_MAP -> { selectedDestination = AppDestination.HOME.name; openVenueMap = true }
                DrawerDestination.FAQ -> selectedDestination = AppDestination.QUESTIONS.name
                DrawerDestination.APP_SETTINGS -> { selectedDestination = AppDestination.HOME.name; openAccount = true; openAccountSettings = true }
                DrawerDestination.ABOUT -> { selectedDestination = AppDestination.HOME.name; openAbout = true }
            }
        }
    ) { openDrawer ->
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                    AppShellTopBar(
                        title = when {
                            openAbout -> "About CyberWeek Africa"
                            openVenueMap -> "KICC Amphitheatre map"
                            openAccountSettings -> "App settings"
                            openAccount -> "Account & Profile"
                            openNotifications -> "Notifications"
                            openPartners -> "Partners & Sponsors"
                            openExhibition -> "Exhibition Centre"
                            openSpeakerDirectory -> "Speakers"
                            else -> if (destination == AppDestination.HOME) "CYBERWEEK AFRICA" else destination.label
                        },
                        onOpenMenu = openDrawer,
                        onBack = {
                            when {
                                openAbout -> openAbout = false
                                openVenueMap -> openVenueMap = false
                                openAccount || openAccountSettings -> { openAccount = false; openAccountSettings = false }
                                openNotifications -> openNotifications = false
                                openPartners -> openPartners = false
                                openExhibition -> openExhibition = false
                                openSpeakerDirectory -> { openSpeakerDirectory = false; pendingSpeakerId = null }
                            }
                        },
                        showBack = openAbout || openVenueMap || openAccount || openAccountSettings || openNotifications || openPartners || openExhibition || openSpeakerDirectory
                    )
            },
            bottomBar = {
                AppBottomNavigation(
                    selectedDestination = destination,
                    onDestinationSelected = {
                        selectedDestination = it.name
                        openExhibition = false
                        openPartners = false
                        openNotifications = false
                        openAccount = false
                        openAccountSettings = false
                        openAbout = false
                        openVenueMap = false
                        openSpeakerDirectory = false
                        pendingSpeakerId = null
                        pendingAgendaSessionId = null
                    }
                )
            }
        ) { contentPadding ->
        if (openVenueMap && destination == AppDestination.HOME) {
            VenueMapScreen(
                onOpenMaps = {
                    try { context.startActivity(KiccVenueMap.intent()) }
                    catch (_: android.content.ActivityNotFoundException) {
                        coroutineScope.launch { snackbarHostState.showSnackbar("No Maps app or browser is available to open this venue.") }
                    }
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
        } else if (openAbout && destination == AppDestination.HOME) {
            AboutCyberWeekScreen(installInfo.versionName ?: "Unavailable", onBack = { openAbout = false }, modifier = Modifier.fillMaxSize().padding(contentPadding))
        } else if (openAccount && destination == AppDestination.HOME) {
            AccountScreen(
                database = database,
                themePreferences = themePreferences,
                notificationRepository = notificationRepository,
                onClose = { openAccount = false; openAccountSettings = false },
                onOpenAgenda = { openAccount = false; openAccountSettings = false; selectedDestination = AppDestination.AGENDA.name },
                onOpenQuestions = { openAccount = false; openAccountSettings = false; selectedDestination = AppDestination.QUESTIONS.name },
                onOpenNetworking = { openAccount = false; openAccountSettings = false; selectedDestination = AppDestination.SOCIAL.name },
                onReplayOnboarding = { onboardingRepository.replayOnboarding(); openAccount = false; openAccountSettings = false },
                startAtSettings = openAccountSettings,
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
        } else if (openNotifications && destination == AppDestination.HOME) {
            NotificationsScreen(
                repository = notificationRepository,
                onClose = { openNotifications = false },
                onOpenSession = { sessionId ->
                    pendingAgendaSessionId = sessionId
                    openNotifications = false
                    selectedDestination = AppDestination.AGENDA.name
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
        } else if (openPartners && destination == AppDestination.HOME) {
            PartnersSponsorsFlow(
                catalog = partnerCatalog,
                onClose = { openPartners = false },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
        } else if (openExhibition && destination == AppDestination.HOME) {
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
                partners = partnerCatalog,
                onOpenPartners = { openPartners = true },
                onNavigate = { selectedDestination = it.name },
                onOpenExhibition = { openExhibition = true },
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
                initialSpeakerId = pendingSpeakerId,
                openSpeakerDirectoryOnStart = openSpeakerDirectory,
                onInitialNavigationConsumed = {
                    pendingAgendaSessionId = null
                    pendingSpeakerId = null
                    openSpeakerDirectory = false
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
            AppDestination.SOCIAL -> NetworkingScreen(
                database = database,
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
            AppDestination.GALLERY -> GalleryScreen(
                onOpenCollection = { collection ->
                    if (!openPhotoCollection(context, collection)) {
                        coroutineScope.launch { snackbarHostState.showSnackbar("No app is available to open this photo collection.") }
                    }
                },
                modifier = Modifier.fillMaxSize().padding(contentPadding)
            )
            AppDestination.CHAT -> ChatRoomScreen(Modifier.fillMaxSize().padding(contentPadding))
            AppDestination.QUESTIONS -> QuestionsScreen(database = database, onAction = { action ->
                when (action.type) {
                    AssistantActionType.OPEN_AGENDA -> selectedDestination = AppDestination.AGENDA.name
                    AssistantActionType.OPEN_AGENDA_SESSION -> { pendingAgendaSessionId = action.recordId; selectedDestination = AppDestination.AGENDA.name }
                    AssistantActionType.OPEN_SPEAKER -> { pendingSpeakerId = action.recordId; openSpeakerDirectory = true; selectedDestination = AppDestination.AGENDA.name }
                    AssistantActionType.OPEN_PARTNERS -> { openPartners = true; selectedDestination = AppDestination.HOME.name }
                    AssistantActionType.OPEN_EXHIBITION -> { openExhibition = true; selectedDestination = AppDestination.HOME.name }
                    AssistantActionType.OPEN_NETWORKING -> selectedDestination = AppDestination.SOCIAL.name
                }
            }, modifier = Modifier.fillMaxSize().padding(contentPadding))
        }
        }
    }
}

@Composable
internal fun AppShellTopBar(title: String, onOpenMenu: () -> Unit, onBack: () -> Unit, showBack: Boolean) {
    androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showBack) {
                com.cyberweekcompanion.app.ui.components.IconButton(
                    imageVector = com.adamglin.PhosphorIcons.Regular.ArrowLeft,
                    contentDescription = "Go back",
                    onClick = onBack
                )
            }
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            com.cyberweekcompanion.app.ui.components.IconButton(
                imageVector = com.adamglin.PhosphorIcons.Regular.List,
                contentDescription = "Open app menu",
                onClick = onOpenMenu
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
