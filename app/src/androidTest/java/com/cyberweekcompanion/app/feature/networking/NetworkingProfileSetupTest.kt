package com.cyberweekcompanion.app.feature.networking

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import com.cyberweekcompanion.app.MainActivity
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class NetworkingProfileSetupTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test fun requiredFirstUseSetupHasNoSkipOrBackAndOnlyRequiresName() {
        var savedName: String? = null
        var backCalled = false
        composeRule.activity.runOnUiThread {
            composeRule.activity.setContent {
                CyberweekCompanionTheme {
                    ProfileEditor(existing = null, onBack = { backCalled = true }, onSave = { savedName = it.fullName }, onDelete = {}, modifier = androidx.compose.ui.Modifier, allowDelete = false, allowBack = false, requiredForFirstUse = true)
                }
            }
        }
        composeRule.onNodeWithText("Create your attendee profile").assertIsDisplayed()
        composeRule.onNodeWithText("Create a local profile to continue. Only your name is required; this profile is stored on this device and is not a verified identity.").assertIsDisplayed()
        composeRule.onNodeWithText("Save profile").assertIsNotEnabled()
        composeRule.onAllNodesWithText("Skip").assertCountEquals(0)
        composeRule.onAllNodesWithText("Back to Networking").assertCountEquals(0)
        composeRule.activity.onBackPressedDispatcher.onBackPressed()
        composeRule.runOnIdle { assertFalse(backCalled) }
        composeRule.onNodeWithText("Name *").performTextInput("Attendee Name")
        composeRule.onNodeWithText("Save profile").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertFalse(backCalled) }
        composeRule.runOnIdle { org.junit.Assert.assertEquals("Attendee Name", savedName) }
    }
}
