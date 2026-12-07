package com.cyberweekcompanion.app.feature.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class OnboardingAndAboutScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun splashUsesSuppliedPhotoAndLogoWithGetStartedActionOnly() {
        var finished = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                OnboardingScreen(onFinish = { finished = true })
            }
        }
        composeRule.onNodeWithTag("splash-screen").assertIsDisplayed()
        composeRule.onNodeWithTag("splash-background").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("CyberWeek Africa logo").assertIsDisplayed()
        composeRule.onNodeWithTag("splash-get-started").assertIsDisplayed().performClick()
        assertEquals(true, finished)
        assertFalse(composeRule.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty())
        assertFalse(composeRule.onAllNodesWithText("Your event companion").fetchSemanticsNodes().isNotEmpty())
        assertFalse(composeRule.onAllNodesWithText("A considered place", substring = true).fetchSemanticsNodes().isNotEmpty())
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
