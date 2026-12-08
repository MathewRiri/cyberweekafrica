package com.cyberweekcompanion.app.feature.account

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.cyberweekcompanion.app.data.local.NetworkingProfileEntity
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import com.cyberweekcompanion.app.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AccountProfileScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun profileOverviewShowsSavedDataAndOmitsSettingsAndVisibilitySections() {
        val saved = NetworkingProfileEntity(
            fullName = "Saved local name",
            professionalTitle = "Saved role",
            organisation = "Saved organisation",
            publicFields = "fullName"
        )
        setAccountContent(profile = saved, settingsOnly = false)
        composeRule.onNodeWithText("Saved local name").assertIsDisplayed()
        composeRule.onNodeWithText("Saved role", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Saved organisation", substring = true).assertIsDisplayed()
        assertAbsent("Accounts")
        assertAbsent("Change Password")
        assertAbsent("PROFILE VISIBILITY")
        assertAbsent("Appearance")
        assertAbsent("Notifications")
        assertAbsent("App Settings")
        composeRule.onNodeWithText("App version V1.1.16").assertIsDisplayed()
    }

    @Test fun appSettingsKeepsAppearanceAndNotificationAccess() {
        setAccountContent(profile = null, settingsOnly = true)
        composeRule.onNodeWithText("App Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onNodeWithText("System default").assertIsDisplayed()
        composeRule.onNodeWithText("Notifications", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Clear notification history (0)").assertIsDisplayed()
    }

    private fun setAccountContent(profile: NetworkingProfileEntity?, settingsOnly: Boolean) {
        composeRule.setContent {
            CyberweekCompanionTheme {
                AccountOverview(
                    profile = profile, connectionCount = 0, savedSessionCount = 0,
                    theme = ThemeMode.SYSTEM, unreadCount = 0, notificationCount = 0,
                    onBack = {}, settingsOnly = settingsOnly, onEditProfile = {}, onOpenQr = {},
                    onOpenNotifications = {}, onThemeChanged = {}, onOpenAgenda = {},
                    onOpenQuestions = {}, onOpenNetworking = {},
                    onReplayOnboarding = {}, onConfirmation = {}, appVersion = "1.0",
                    modifier = Modifier
                )
            }
        }
    }

    private fun assertAbsent(label: String) {
        assertEquals(0, composeRule.onAllNodesWithText(label).fetchSemanticsNodes().size)
    }
}
