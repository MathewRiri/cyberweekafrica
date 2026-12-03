package com.cyberweekcompanion.app.ui.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppBottomNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun retainsFiveDestinationsAndSelectsAgendaAndAssistant() {
        assertEquals(
            listOf("Home", "Agenda", "Assistant", "Questions", "Social"),
            AppDestination.entries.map { it.label }
        )
        var selectedDestination = AppDestination.HOME
        composeRule.setContent {
            CyberweekCompanionTheme {
                AppBottomNavigation(
                    selectedDestination = selectedDestination,
                    onDestinationSelected = { selectedDestination = it }
                )
            }
        }

        composeRule.onNodeWithText("Agenda").performClick()
        assertEquals(AppDestination.AGENDA, selectedDestination)

        composeRule.onNodeWithContentDescription("Assistant").performClick()
        assertEquals(AppDestination.ASSISTANT, selectedDestination)
    }
}
