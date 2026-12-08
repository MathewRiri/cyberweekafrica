package com.cyberweekcompanion.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppBottomNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fillsAvailableWidthShowsLabelsAndPreservesNavigationBehavior() {
        assertEquals(
            listOf("Home", "Agenda", "Questions", "Social", "Chat"),
            bottomNavigationDestinations.map { it.label }
        )
        var selectedDestination = AppDestination.HOME
        composeRule.setContent {
            CyberweekCompanionTheme {
                Box(Modifier.width(360.dp)) {
                    AppBottomNavigation(
                        selectedDestination = selectedDestination,
                        onDestinationSelected = { selectedDestination = it }
                    )
                }
            }
        }
        composeRule.onNodeWithTag("bottom-navigation-bar").assertWidthIsEqualTo(344.dp)
        listOf("Home", "Agenda", "Questions", "Social", "Chat").forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
        assertEquals(0, composeRule.onAllNodesWithText("Gallery").fetchSemanticsNodes().size)
        composeRule.onNodeWithContentDescription("Home").assertIsSelected()

        composeRule.onNodeWithContentDescription("Agenda").performClick()
        assertEquals(AppDestination.AGENDA, selectedDestination)

        composeRule.onNodeWithContentDescription("Questions").performClick()
        assertEquals(AppDestination.QUESTIONS, selectedDestination)
        composeRule.onNodeWithContentDescription("Social").performClick()
        assertEquals(AppDestination.SOCIAL, selectedDestination)
        composeRule.onNodeWithContentDescription("Chat").performClick()
        assertEquals(AppDestination.CHAT, selectedDestination)
    }
}
