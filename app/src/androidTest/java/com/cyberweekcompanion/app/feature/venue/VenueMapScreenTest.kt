package com.cyberweekcompanion.app.feature.venue

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class VenueMapScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun verifiedVenueHasAnAccessibleMapsAction() {
        var opened = 0
        composeRule.setContent { CyberweekCompanionTheme { VenueMapScreen(onOpenMaps = { opened++ }) } }
        composeRule.onNodeWithText("KICC Amphitheatre").assertIsDisplayed()
        composeRule.onNodeWithText("Harambee Avenue, Nairobi, Kenya").assertIsDisplayed()
        composeRule.onNodeWithText("Open venue in Maps").assertIsDisplayed().performClick()
        assertEquals(1, opened)
    }
}
