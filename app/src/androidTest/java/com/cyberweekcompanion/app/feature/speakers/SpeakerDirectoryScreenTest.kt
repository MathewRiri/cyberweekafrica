package com.cyberweekcompanion.app.feature.speakers

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.cyberweekcompanion.app.data.local.AgendaProgramSource
import com.cyberweekcompanion.app.data.local.SpeakerDirectorySource
import com.cyberweekcompanion.app.ui.theme.CyberweekCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SpeakerDirectoryScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun directoryImportsTheSourceCountAndSearchesPublishedNames() {
        val speakers = SpeakerDirectorySource.load(context)
        val sessions = AgendaProgramSource.load(context)
        assertEquals(47, speakers.size)

        composeRule.setContent {
            CyberweekCompanionTheme {
                SpeakerDirectoryScreen(speakers, sessions, onBackToAgenda = {}, onOpenSession = {})
            }
        }
        composeRule.onNodeWithText("47 names from the published speaker directory.").assertIsDisplayed()
        composeRule.onNodeWithTag("speaker-search").performClick()
        composeRule.onNodeWithTag("speaker-search").performTextInput("Sarah Ahura")
        composeRule.onNodeWithTag("speaker-directory-list").performScrollToNode(hasText("Sarah Ahura"))
        composeRule.onNodeWithText("Sarah Ahura").performClick()
        composeRule.onNodeWithTag("speaker-profile-screen").assertIsDisplayed()
        composeRule.onNodeWithText("Sarah Ahura").assertIsDisplayed()
    }

    @Test
    fun missingPortraitUsesInitialsAndVerifiedSessionOpensByItsProgrammeId() {
        val speakers = SpeakerDirectorySource.load(context)
        val sessions = AgendaProgramSource.load(context)
        val speaker = speakers.first { it.fullName == "Sarah Ahura" }
        assertTrue(speaker.relatedSessionIds.isNotEmpty())
        val relatedSession = sessions.first { it.id == speaker.relatedSessionIds.first() }
        var openedSessionId: String? = null

        composeRule.setContent {
            CyberweekCompanionTheme {
                SpeakerDirectoryScreen(
                    speakers,
                    sessions,
                    onBackToAgenda = {},
                    onOpenSession = { openedSessionId = it }
                )
            }
        }
        composeRule.onNodeWithTag("speaker-directory-list").performScrollToNode(hasText(speaker.fullName))
        composeRule.onNodeWithText(speaker.fullName).performClick()
        composeRule.onNodeWithTag("speaker-avatar-fallback-${speaker.id}").assertIsDisplayed()
        composeRule.onNodeWithText(relatedSession.title).performClick()
        assertEquals(relatedSession.id, openedSessionId)
    }
}
