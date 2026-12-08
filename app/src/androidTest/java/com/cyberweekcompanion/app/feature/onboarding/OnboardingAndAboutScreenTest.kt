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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import com.cyberweekcompanion.app.R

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

    @Test fun splashAssetsKeepThePhotoAndTransparentOriginalLogo() {
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        val logo = BitmapFactory.decodeResource(resources, R.drawable.cyberweek_africa_logo)
        val background = BitmapFactory.decodeResource(resources, R.drawable.splash_background)
        assertEquals(1500, logo.width)
        assertEquals(1500, logo.height)
        assertEquals(Bitmap.Config.ARGB_8888, logo.config)
        assertTrue((0 until logo.height).any { y -> (0 until logo.width).any { x -> (logo.getPixel(x, y) ushr 24) < 255 } })
        assertEquals(1080, background.width)
        assertEquals(2400, background.height)
        logo.recycle()
        background.recycle()
    }

    @Test fun aboutShowsSupplied2027DatesAndRoiThemeWithoutPolicyLinks() {
        composeRule.setContent {
            CyberweekCompanionTheme { AboutCyberWeekScreen("1.1.16", onBack = {}) }
        }
        composeRule.onNodeWithText("CyberWeek Africa Companion").assertIsDisplayed()
        composeRule.onNodeWithText("October 26–29, 2027", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Theme: ROI", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("App version V1.1.16").assertIsDisplayed()
        val texts = composeRule.onAllNodesWithText("http", substring = true).fetchSemanticsNodes()
        assertFalse(texts.isNotEmpty())
    }
}
