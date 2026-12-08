package com.cyberweekcompanion.app.feature.navigation

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GlobalNavigationDrawerTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun drawerShowsLiveUnreadCountAndClosesAfterSelection() {
        var selected: DrawerDestination? = null
        composeRule.setContent {
            CyberweekCompanionTheme {
                GlobalNavigationDrawer(unreadCount = 4, onDestinationSelected = { selected = it }) { openDrawer ->
                    TextButton(onClick = openDrawer) { Text("Open drawer") }
                }
            }
        }
        composeRule.onNodeWithText("Open drawer").performClick()
        composeRule.onNodeWithText("Notifications").assertIsDisplayed()
        composeRule.onNodeWithText("4").assertIsDisplayed()
        composeRule.onNodeWithText("Notifications").performClick()
        assertEquals(DrawerDestination.NOTIFICATIONS, selected)
        composeRule.waitUntil(3_000) {
            composeRule.onAllNodesWithText("Notifications").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test fun systemBackClosesDrawerBeforeLeavingCurrentContent() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                GlobalNavigationDrawer(unreadCount = 0, onDestinationSelected = {}) { openDrawer ->
                    TextButton(onClick = openDrawer) { Text("Current destination") }
                }
            }
        }
        composeRule.onNodeWithText("Current destination").performClick()
        composeRule.onNodeWithText("Account & Profile").assertIsDisplayed()
        pressBack()
        assertEquals(0, composeRule.onAllNodesWithText("Account & Profile").fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Current destination").assertIsDisplayed()
    }

    @Test fun galleryAndChatRoomAreAvailableFromDrawerExactlyOnce() {
        val selected = mutableListOf<DrawerDestination>()
        composeRule.setContent {
            CyberweekCompanionTheme {
                GlobalNavigationDrawer(unreadCount = 0, onDestinationSelected = { selected += it }) { openDrawer ->
                    TextButton(onClick = openDrawer) { Text("Open drawer") }
                }
            }
        }
        composeRule.onNodeWithText("Open drawer").performClick()
        composeRule.onNodeWithText("Gallery").assertIsDisplayed()
        composeRule.onNodeWithText("Gallery").performClick()
        assertEquals(listOf(DrawerDestination.GALLERY), selected)
        composeRule.onNodeWithText("Open drawer").performClick()
        composeRule.onNodeWithText("Chat Room").assertIsDisplayed()
        composeRule.onNodeWithText("Chat Room").performClick()
        assertEquals(listOf(DrawerDestination.GALLERY, DrawerDestination.CHAT_ROOM), selected)
    }
}
