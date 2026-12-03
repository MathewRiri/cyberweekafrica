package com.cyberweekcompanion.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.cyberweekcompanion.app.ui.navigation.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainActivityPhaseFourTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeFeaturedCardOpensTheSameDayOneAgendaDetail() {
        composeRule.onNodeWithTag("home-screen-list")
            .performScrollToNode(hasText("Arrival, Registration & Executive Networking"))
        composeRule.onNodeWithTag("home-featured-programme").performClick()
        composeRule.onNodeWithText("Arrival, Registration & Executive Networking").assertIsDisplayed()
        composeRule.onNodeWithText("Source: CyberWeek Africa 2026 brochure, page 7.").assertIsDisplayed()
    }

    @Test
    fun homeSpeakerEntryOpensDirectoryWithoutChangingBottomDestinations() {
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Browse speakers"))
        composeRule.onNodeWithText("Browse speakers").performClick()
        composeRule.onNodeWithText("Speakers").assertIsDisplayed()
        composeRule.onNodeWithText("47 names from the published speaker directory.").assertIsDisplayed()
        assertEquals(listOf("Home", "Agenda", "Assistant", "Questions", "Social"), AppDestination.entries.map { it.label })
    }
}
