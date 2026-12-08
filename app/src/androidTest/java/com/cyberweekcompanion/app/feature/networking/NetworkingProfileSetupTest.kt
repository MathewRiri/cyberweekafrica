package com.cyberweekcompanion.app.feature.networking

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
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
        composeRule.onNodeWithText("Full names *").performTextInput("Attendee Name")
        composeRule.onNodeWithText("Save profile").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertFalse(backCalled) }
        composeRule.runOnIdle { org.junit.Assert.assertEquals("Attendee Name", savedName) }
    }

    @Test fun profileFieldsAddLinkAndSingleQrSharingSwitchAreSeparate() {
        var saved: com.cyberweekcompanion.app.data.model.NetworkingProfile? = null
        composeRule.activity.runOnUiThread {
            composeRule.activity.setContent {
                CyberweekCompanionTheme {
                    ProfileEditor(existing = null, onBack = {}, onSave = { saved = it }, onDelete = {}, modifier = androidx.compose.ui.Modifier, allowDelete = false, allowBack = false)
                }
            }
        }
        listOf("Full names *", "Organization name", "Email", "Role", "Bio", "Connect socials", "Add link", "QR SHARING", "Share completed profile details").forEach {
            composeRule.onNodeWithText(it).assertIsDisplayed()
        }
        composeRule.onNodeWithTag("share-all-qr").assertIsOff()
        composeRule.onNodeWithText("Full names *").performTextInput("Saved profile name")
        composeRule.onNodeWithText("Add link").performClick()
        composeRule.onNodeWithText("Social link 1").assertIsDisplayed().performTextInput("https://example.test/profile")
        composeRule.onNodeWithTag("share-all-qr").performClick()
        composeRule.onNodeWithText("Save profile").performClick()
        composeRule.runOnIdle {
            org.junit.Assert.assertEquals(listOf("https://example.test/profile"), saved?.socialLinks)
            org.junit.Assert.assertEquals(setOf("fullName"), saved?.publicFields)
            org.junit.Assert.assertEquals(true, saved?.shareAllFieldsInQr)
        }
    }

    @Test fun legacyPartialConsentMustBeConfirmedBeforeAllFieldsAreShared() {
        var saved: com.cyberweekcompanion.app.data.model.NetworkingProfile? = null
        val legacy = com.cyberweekcompanion.app.data.local.NetworkingProfileEntity(
            fullName = "Saved attendee", organisation = "Approved organisation", email = "private@example.test", publicFields = "fullName,organisation"
        )
        composeRule.activity.runOnUiThread {
            composeRule.activity.setContent {
                CyberweekCompanionTheme {
                    ProfileEditor(existing = legacy, onBack = {}, onSave = { saved = it }, onDelete = {}, modifier = androidx.compose.ui.Modifier, allowDelete = false)
                }
            }
        }
        composeRule.onNodeWithTag("share-all-qr").performClick()
        composeRule.onNodeWithTag("share-all-qr").performClick()
        composeRule.onNodeWithText("Share all completed details?").assertIsDisplayed()
        composeRule.onNodeWithText("Share all details").performClick()
        composeRule.onNodeWithText("Save profile").performClick()
        composeRule.runOnIdle {
            org.junit.Assert.assertEquals(true, saved?.shareAllFieldsInQr)
            org.junit.Assert.assertEquals(setOf("fullName", "organisation"), saved?.publicFields)
        }
    }

    @Test fun savingLegacyProfileWithoutChangingSwitchPreservesItsPreviousFieldConsent() {
        var saved: com.cyberweekcompanion.app.data.model.NetworkingProfile? = null
        val legacy = com.cyberweekcompanion.app.data.local.NetworkingProfileEntity(
            fullName = "Saved attendee", organisation = "Approved organisation", email = "private@example.test", publicFields = "fullName,organisation"
        )
        composeRule.activity.runOnUiThread {
            composeRule.activity.setContent {
                CyberweekCompanionTheme {
                    ProfileEditor(existing = legacy, onBack = {}, onSave = { saved = it }, onDelete = {}, modifier = androidx.compose.ui.Modifier, allowDelete = false)
                }
            }
        }
        composeRule.onNodeWithText("Save profile").performClick()
        composeRule.runOnIdle {
            org.junit.Assert.assertNull(saved?.shareAllFieldsInQr)
            org.junit.Assert.assertEquals(setOf("fullName", "organisation"), saved?.publicFields)
        }
    }
}
