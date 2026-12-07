package com.cyberweekcompanion.app.feature.gallery

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GalleryScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun listsDaysAndOpensSelectedSuppliedCollection() {
        var opened: PhotoCollection? = null
        composeRule.setContent {
            CyberweekCompanionTheme { GalleryScreen(onOpenCollection = { opened = it }) }
        }
        composeRule.onNodeWithTag("gallery-screen").assertIsDisplayed()
        composeRule.onNodeWithText("Day 1").assertIsDisplayed()
        composeRule.onNodeWithTag("gallery-screen").performScrollToNode(hasText("Day 4"))
        composeRule.onNodeWithText("Day 4").assertIsDisplayed()
        composeRule.onNodeWithTag("gallery-open-day-3").performClick()
        assertEquals(cyberWeekPhotoCollections[2], opened)
    }
}
