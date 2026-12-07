package com.cyberweekcompanion.app.feature.networking

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NetworkingActionsTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun allFourNetworkingActionsHaveReadableLabelsAndInvokeTheirCallbacks() {
        val invoked = mutableListOf<String>()
        composeRule.setContent {
            CyberweekCompanionTheme {
                NetworkingActions(
                    onShareQr = { invoked += "Share QR" },
                    onCopyProfile = { invoked += "Copy profile" },
                    onEditProfile = { invoked += "Edit profile" },
                    onQrDetails = { invoked += "QR details" }
                )
            }
        }
        val labels = listOf("Share QR", "Copy profile", "Edit profile", "QR details")
        labels.forEach { label ->
            composeRule.onNodeWithContentDescription(label).assertIsDisplayed().performClick()
            composeRule.onNodeWithText(label).assertIsDisplayed()
        }
        composeRule.runOnIdle { assertEquals(labels, invoked) }
    }
}
