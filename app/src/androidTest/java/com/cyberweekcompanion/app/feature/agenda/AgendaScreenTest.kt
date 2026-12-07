package com.cyberweekcompanion.app.feature.agenda

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.runtime.mutableStateOf
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import com.cyberweekcompanion.app.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test

class AgendaScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun allFourDayTabsSelectTheirProgrammeDay() {
        composeRule.setContent { CyberweekCompanionTheme { AgendaScreen() } }
        composeRule.onNodeWithTag("agenda-day-tab-2").performClick()
        composeRule.onNodeWithText("Financial Crime 360° & Digital Trust").assertIsDisplayed()
        composeRule.onNodeWithTag("agenda-day-tab-4").performClick()
        composeRule.onNodeWithText("Cybercrime, AI Governance, Privacy & Human Security").assertIsDisplayed()
    }

    @Test
    fun searchIncludesResultsOutsideTheSelectedDay() {
        composeRule.setContent { CyberweekCompanionTheme { AgendaScreen() } }
        composeRule.onNodeWithTag("agenda-day-tab-2").performClick()
        composeRule.onNodeWithTag("agenda-search-toggle").performClick()
        composeRule.onNodeWithTag("agenda-search-field").performClick()
        composeRule.onNodeWithTag("agenda-search-field").performTextInput("Maro")
        composeRule.onNodeWithTag("agenda-session-list").performScrollToNode(hasTestTag("agenda-session-p7-28"))
        composeRule.onNodeWithTag("agenda-session-p7-28").assertIsDisplayed()
    }

    @Test
    fun compactToolbarKeepsFiltersAndMyAgendaAndSearchCanCollapse() {
        composeRule.setContent { CyberweekCompanionTheme { AgendaScreen() } }
        composeRule.onNodeWithTag("agenda-filter-button").assertIsDisplayed()
        composeRule.onNodeWithText("My Agenda").assertIsDisplayed()
        composeRule.onNodeWithTag("agenda-search-toggle").performClick()
        composeRule.onNodeWithTag("agenda-search-field").assertIsDisplayed()
        composeRule.onNodeWithTag("agenda-search-toggle").performClick()
        composeRule.onAllNodesWithTag("agenda-search-field").assertCountEquals(0)
        composeRule.onNodeWithTag("agenda-filter-button").assertIsDisplayed()
        composeRule.onNodeWithText("My Agenda").assertIsDisplayed()
        composeRule.onAllNodesWithText("Browse speakers").assertCountEquals(0)
        composeRule.onAllNodesWithText("27–30 October 2026").assertCountEquals(0)
    }

    @Test
    fun sessionTapOpensBrochureSourcedDetails() {
        composeRule.setContent { CyberweekCompanionTheme { AgendaScreen() } }
        composeRule.onNodeWithTag("agenda-day-tab-3").performClick()
        composeRule.onNodeWithTag("agenda-session-list").performScrollToNode(hasTestTag("agenda-session-p14-48"))
        composeRule.onNodeWithTag("agenda-session-p14-48").performClick()
        composeRule.onNodeWithText("Source: CyberWeek Africa 2026 brochure, page 14.").assertIsDisplayed()
        composeRule.onAllNodesWithText("View Agenda session").assertCountEquals(0)
    }

    @Test
    fun agendaRendersInLightAndDarkThemes() {
        val themeMode = mutableStateOf(ThemeMode.LIGHT)
        composeRule.setContent { CyberweekCompanionTheme(themeMode = themeMode.value) { AgendaScreen() } }
        composeRule.onNodeWithText("Agenda").assertIsDisplayed()
        composeRule.runOnIdle { themeMode.value = ThemeMode.DARK }
        composeRule.onNodeWithText("Agenda").assertIsDisplayed()
    }
}
