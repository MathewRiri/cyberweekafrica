package com.cyberweekcompanion.app.feature.networking

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.Modifier
import com.cyberweekcompanion.app.data.local.ConnectionEntity
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class ConnectionsSearchTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun titleRowExpandsSearchAndFiltersSavedConnections() {
        val records = listOf(
            ConnectionEntity("a", "Attendee One", organisation = "Blue Lab", connectedAt = 1),
            ConnectionEntity("b", "Attendee Two", organisation = "Green Lab", connectedAt = 2)
        )
        composeRule.setContent {
            CyberweekCompanionTheme {
                ConnectionsScreen(records, {}, {}, {}, Modifier)
            }
        }
        composeRule.onNodeWithText("My connections").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Search connections").performClick()
        composeRule.onNodeWithTag("connections-search-field").performTextInput("Blue")
        composeRule.onNodeWithText("Attendee One").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Attendee Two").fetchSemanticsNodes().size)
        composeRule.onNodeWithContentDescription("Close search").performClick()
        composeRule.onNodeWithText("Attendee Two").assertIsDisplayed()
    }
}
