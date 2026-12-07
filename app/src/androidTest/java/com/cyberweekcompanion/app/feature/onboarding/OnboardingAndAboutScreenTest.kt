package com.cyberweekcompanion.app.feature.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class OnboardingAndAboutScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun welcomeUsesBrandAndCanContinueOrSkipWithoutAccount() {
        var finished = false
        var skipped = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                OnboardingScreen(step = 0, onStep = {}, onSkip = { skipped = true }, onFinish = { finished = true })
            }
        }
        composeRule.onNodeWithText("Your event companion").assertIsDisplayed()
        composeRule.onNodeWithText("October 26–29, 2027 · Theme: ROI").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").performClick()
        assertEquals(true, finished)
        composeRule.onNodeWithText("Skip").performClick()
        assertEquals(true, skipped)
    }

    @Test fun aboutShowsSupplied2027DatesAndRoiThemeWithoutPolicyLinks() {
        composeRule.setContent {
            CyberweekCompanionTheme { AboutCyberWeekScreen("1.0", onBack = {}) }
        }
        composeRule.onNodeWithText("CyberWeek Africa Companion").assertIsDisplayed()
        composeRule.onNodeWithText("October 26–29, 2027", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Theme: ROI", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("App version 1.0").assertIsDisplayed()
        val texts = composeRule.onAllNodesWithText("http", substring = true).fetchSemanticsNodes()
        assertFalse(texts.isNotEmpty())
    }
}
