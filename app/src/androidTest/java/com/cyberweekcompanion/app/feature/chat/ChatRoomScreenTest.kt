package com.cyberweekcompanion.app.feature.chat

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Rule
import org.junit.Test

class ChatRoomScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun clearlyExplainsMessagingIsNotConnected() {
        composeRule.setContent { CyberweekCompanionTheme { ChatRoomScreen() } }
        composeRule.onNodeWithText("Messages").assertIsDisplayed()
        composeRule.onNodeWithText("Chat is not connected yet").assertIsDisplayed()
        composeRule.onNodeWithText("There is no messaging service connected to this app. No attendee messages or conversations are available.").assertIsDisplayed()
    }
}
