package com.cyberweekcompanion.app.feature.account

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import com.cyberweekcompanion.app.data.local.NetworkingProfileEntity
import com.cyberweekcompanion.app.ui.theme.ThemeMode
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AccountProfileScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun profileOverviewShowsSavedValuesAndNoUnsupportedAccountOptions() {
        val saved = NetworkingProfileEntity(
            fullName = "Saved local name",
            professionalTitle = "Saved role",
            organisation = "Saved organisation",
            interests = "",
            introduction = "",
            email = "",
            website = "",
            publicFields = "fullName"
        )
        composeRule.setContent {
            CyberweekCompanionTheme {
                AccountOverview(
                    profile = saved, connectionCount = 0, savedSessionCount = 0,
                    theme = ThemeMode.SYSTEM, unreadCount = 0, notificationCount = 0,
                    onBack = {}, settingsOnly = false, onEditProfile = {}, onOpenQr = {},
                    onOpenNotifications = {}, onThemeChanged = {}, onOpenAgenda = {},
                    onOpenQuestions = {}, onOpenNetworking = {}, onOpenSettings = {},
                    onReplayOnboarding = {}, onConfirmation = {}, appVersion = "1.0",
                    modifier = Modifier
                )
            }
        }
        composeRule.onNodeWithText("Saved local name").assertIsDisplayed()
        composeRule.onNodeWithText("Saved role · Saved organisation").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Accounts").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Change Password").fetchSemanticsNodes().size)
        composeRule.onNodeWithText("App version 1.0").assertIsDisplayed()
    }
}
