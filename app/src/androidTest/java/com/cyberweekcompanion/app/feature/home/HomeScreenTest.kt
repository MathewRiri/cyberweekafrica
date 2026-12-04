package com.cyberweekcompanion.app.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.cyberweekcompanion.app.ui.navigation.AppDestination
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun featuredProgrammeUsesPublishedEntryAndAnnouncementsRemainEmpty() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {})
            }
        }

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Arrival, Registration & Executive Networking"))
        composeRule.onNodeWithText("Arrival, Registration & Executive Networking").assertIsDisplayed()
        composeRule.onNodeWithText("Tuesday, 27 October 2026").assertIsDisplayed()
        composeRule.onNodeWithText("08:00–08:45").assertIsDisplayed()
        composeRule.onNodeWithText("Secretariat").assertIsDisplayed()
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("No announcements yet"))
        composeRule.onNodeWithText("No announcements yet").assertIsDisplayed()
    }

    @Test
    fun exploreProgrammeNavigatesToExistingAgendaDestination() {
        var destination: AppDestination? = null
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = { destination = it }, onUnavailableAction = {})
            }
        }

        composeRule.onNodeWithText("Explore programme").performClick()

        assertEquals(AppDestination.AGENDA, destination)
    }

    @Test
    fun featuredProgrammeOpensTheExistingAgendaSessionId() {
        var sessionId: String? = null
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(
                    onNavigate = {},
                    onUnavailableAction = {},
                    onOpenProgrammeSession = { sessionId = it }
                )
            }
        }
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Arrival, Registration & Executive Networking"))
        composeRule.onNodeWithTag("home-featured-programme").performClick()
        assertEquals("p7-22", sessionId)
    }

    @Test
    fun homeOmitsSpeakerSectionAndQuickWayCardAndKeepsFiveDestinations() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {})
            }
        }
        composeRule.onAllNodesWithText("Browse speakers").assertCountEquals(0)
        composeRule.onAllNodesWithText("Speakers", useUnmergedTree = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("A quick way around").assertCountEquals(0)
        assertEquals(listOf("Home", "Agenda", "Assistant", "Questions", "Social"), AppDestination.entries.map { it.label })
    }

    @Test
    fun homeHeaderHasOneAccessibleMenuControlInsteadOfAccountAndBellButtons() {
        var opened = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {}, onOpenMenu = { opened = true })
            }
        }

        composeRule.onNodeWithContentDescription("Open app menu").assertIsDisplayed().performClick()

        assertEquals(true, opened)
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Notifications").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Account and preferences").fetchSemanticsNodes().size)
    }

    @Test
    fun myAgendaOpensAgendaAndNetworkingShowsUnavailableCallback() {
        var destination: AppDestination? = null
        var unavailableAction: String? = null
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(
                    onNavigate = { destination = it },
                    onUnavailableAction = { unavailableAction = it }
                )
            }
        }

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("My Agenda"))
        composeRule.onNodeWithText("My Agenda").performClick()
        assertEquals(AppDestination.AGENDA, destination)

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Networking"))
        composeRule.onNodeWithText("Networking").performClick()
        assertEquals("Networking", unavailableAction)

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Exhibition Centre"))
        composeRule.onNodeWithText("Exhibition Centre").performClick()
        assertEquals("Exhibition Centre", unavailableAction)

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Sponsors and Exhibitors"))
        composeRule.onNodeWithText("Sponsors and Exhibitors").performClick()
        assertEquals("Sponsors and Exhibitors", unavailableAction)
    }

    @Test
    fun exhibitionQuickAccessOpensTheExhibitionFlow() {
        var opened = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {}, onOpenExhibition = { opened = true })
            }
        }
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Exhibition Centre"))
        composeRule.onNodeWithText("Exhibition Centre").performClick()
        assertEquals(true, opened)
    }

    @Test
    fun partnersSectionActionOpensDirectoryFlow() {
        var opened = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {}, onOpenPartners = { opened = true })
            }
        }
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("View all"))
        composeRule.onNodeWithText("View all").performClick()
        assertEquals(true, opened)
    }

    @Test
    fun welcomeIsGenericAndPartnerAreaShowsVerifiedSourceEmptyState() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {})
            }
        }

        composeRule.onNodeWithText("Welcome to your conference companion").assertIsDisplayed()
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("No verified partners listed"))
        composeRule.onNodeWithText("No verified partners listed").assertIsDisplayed()
    }
}
