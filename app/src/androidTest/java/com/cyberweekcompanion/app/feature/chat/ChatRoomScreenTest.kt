package com.cyberweekcompanion.app.feature.chat

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertCountEquals
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Rule
import org.junit.Test

class ChatRoomScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun clearlyExplainsMessagingIsNotConnected() {
        composeRule.setContent { CyberweekCompanionTheme { ChatRoomScreen() } }
        composeRule.onNodeWithText("Messages").assertIsDisplayed()
        composeRule.onNodeWithText("Chat is not connected yet").assertIsDisplayed()
        composeRule.onNodeWithText("This app has no verified sign-in and secure messaging setup, so messages cannot be sent to attendees yet.").assertIsDisplayed()
        composeRule.onAllNodesWithText("Send").assertCountEquals(0)
        composeRule.onAllNodesWithText("No conversations yet").assertCountEquals(0)
    }
}
