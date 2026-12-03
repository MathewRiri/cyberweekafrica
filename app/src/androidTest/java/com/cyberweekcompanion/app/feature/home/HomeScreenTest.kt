package com.cyberweekcompanion.app.feature.home

import androidx.compose.ui.test.assertIsDisplayed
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
    fun programmeAndAnnouncementsUseUnpublishedStates() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {})
            }
        }

        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Programme coming soon"))
        composeRule.onNodeWithText("Programme coming soon").assertIsDisplayed()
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
    fun notificationActionShowsUnavailableStateCallback() {
        var unavailableAction: String? = null
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = { unavailableAction = it })
            }
        }

        composeRule.onNodeWithContentDescription("Notifications").performClick()

        assertEquals("Notifications", unavailableAction)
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
    fun welcomeIsGenericAndPartnerAreaShowsUnpublishedState() {
        composeRule.setContent {
            CyberweekCompanionTheme {
                HomeScreen(onNavigate = {}, onUnavailableAction = {})
            }
        }

        composeRule.onNodeWithText("Welcome to your conference companion").assertIsDisplayed()
        composeRule.onNodeWithTag("home-screen-list").performScrollToNode(hasText("Partner listings coming soon"))
        composeRule.onNodeWithText("Partner listings coming soon").assertIsDisplayed()
    }
}
