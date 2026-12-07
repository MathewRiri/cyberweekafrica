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
import com.cyberweekcompanion.app.data.model.PartnerCatalog
import com.cyberweekcompanion.app.data.model.PartnerRecord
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

        composeRule.onNodeWithText("October 26–29, 2027 · Theme: ROI").assertIsDisplayed()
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
        composeRule.onAllNodesWithText("View Agenda session").assertCountEquals(0)
    }

    @Test
    fun homeShowsFeaturedPartnerNamesWithoutCatalogueDescriptions() {
        val catalog = PartnerCatalog(listOf(
            PartnerRecord("one", "Verified Partner One", "Partner", "Source description one", null, emptyList(), listOf(1)),
            PartnerRecord("two", "Verified Partner Two", "Partner", "Source description two", null, emptyList(), listOf(1))
        ))
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {}, partners = catalog)
            }
        }
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Verified Partner One"))
        composeRule.onNodeWithText("Verified Partner One").assertIsDisplayed()
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Verified Partner Two"))
        composeRule.onNodeWithText("Verified Partner Two").assertIsDisplayed()
        composeRule.onAllNodesWithText("Source description", substring = true).assertCountEquals(0)
    }

    @Test
    fun homeOmitsSpeakerSectionAndQuickWayCardAndKeepsFourDestinations() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {})
            }
        }
        composeRule.onAllNodesWithText("Browse speakers").assertCountEquals(0)
        composeRule.onAllNodesWithText("Speakers", useUnmergedTree = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("A quick way around").assertCountEquals(0)
        assertEquals(listOf("Home", "Agenda", "Questions", "Social"), AppDestination.entries.map { it.label })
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
    fun myAgendaAndNetworkingOpenExistingDestinations() {
        var destination: AppDestination? = null
        var openedExhibition = false
        var openedPartners = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(
                    onNavigate = { destination = it },
                    onUnavailableAction = {},
                    onOpenExhibition = { openedExhibition = true },
                    onOpenPartners = { openedPartners = true }
                )
            }
        }

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("My Agenda"))
        composeRule.onNodeWithText("My Agenda").performClick()
        assertEquals(AppDestination.AGENDA, destination)

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Networking"))
        composeRule.onNodeWithText("Networking").performClick()
        assertEquals(AppDestination.SOCIAL, destination)

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Exhibition Centre"))
        composeRule.onNodeWithText("Exhibition Centre").performClick()
        assertEquals(true, openedExhibition)

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Partners & Sponsors"))
        composeRule.onAllNodesWithText("Partners & Sponsors").get(1).performClick()
        assertEquals(true, openedPartners)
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
    fun centeredViewAllPartnersActionOpensDirectoryFlow() {
        var opened = false
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {}, onOpenPartners = { opened = true })
            }
        }
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("View all partners"))
        composeRule.onNodeWithTag("home-view-all-partners").assertIsDisplayed().performClick()
        assertEquals(true, opened)
    }

    @Test
    fun homeAgendaButtonOpensAgenda() {
        var destination: AppDestination? = null
        composeRule.setContent { CyberweekCompanionTheme { HomeScreen(onNavigate = { destination = it }, onUnavailableAction = {}) } }
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("View Agenda"))
        composeRule.onNodeWithTag("home-agenda-button").assertIsDisplayed().performClick()
        assertEquals(AppDestination.AGENDA, destination)
    }

    @Test
    fun welcomeIsGenericAndPartnerAreaShowsVerifiedSourceEmptyState() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {})
            }
        }

        composeRule.onNodeWithText("Welcome to your conference companion").assertIsDisplayed()
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("No verified partners are available."))
        composeRule.onNodeWithText("No verified partners are available.").assertIsDisplayed()
    }
}
