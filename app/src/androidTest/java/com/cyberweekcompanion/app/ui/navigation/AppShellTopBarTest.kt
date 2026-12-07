package com.cyberweekcompanion.app.ui.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.cyberweekcompanion.app.AppShellTopBar
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AppShellTopBarTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun keepsHamburgerAndShowsAccessibleBackArrowForNestedPages() {
        var menuOpened = false
        var backed = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                AppShellTopBar("Gallery", { menuOpened = true }, { backed = true }, showBack = true)
            }
        }
        composeRule.onNodeWithText("Gallery").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Go back").performClick()
        composeRule.onNodeWithContentDescription("Open app menu").performClick()
        assertTrue(backed)
        assertTrue(menuOpened)
    }
}
