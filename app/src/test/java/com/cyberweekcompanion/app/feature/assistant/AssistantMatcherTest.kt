package com.cyberweekcompanion.app.feature.assistant

import com.cyberweekcompanion.app.data.model.AgendaPillar
import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.AgendaSpeaker
import com.cyberweekcompanion.app.data.model.PartnerRecord
import com.cyberweekcompanion.app.data.model.SessionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class AssistantMatcherTest {
    private val keynote = session("keynote", 1, "KEYNOTE: Cyber Threat Intelligence in the Age of AI", "Dr Amina Sample (KSG)", "09:00â€“09:30", 7)
    private val fridayConflictA = session("friday-a", 4, "AI on Humanitarian food security", "Red Cross (Slovak)", "11:15â€“11:45", 15)
    private val fridayConflictB = session("friday-b", 4, "Conference Report, Resolutions & Action Points", "Conference Secretariat", "11:15â€“11:35", 15)
    private val speaker = AgendaSpeaker("amina", "Dr Amina Sample", "Researcher", "KSG", "Researcher at KSG", null, null, null, "initials", listOf("keynote"))
    private val partner = PartnerRecord("ksg", "Kenya School of Government", "Partner", "Published KSG description.", null, emptyList(), listOf(1, 17))
    private val repository = AssistantRepository(AssistantKnowledge(listOf(keynote, fridayConflictA, fridayConflictB), listOf(speaker), listOf(partner)))

    @Test fun exactEventQuestionReturnsVerifiedFactsAndSource() {
        val response = repository.answer("When and where is CyberWeek Africa?")
        assertTrue(response.answer.contains("October 26–29, 2027"))
        assertTrue(response.answer.contains("ROI"))
        assertTrue(response.answer.contains("KICC, Nairobi"))
        assertEquals(AssistantConfidence.HIGH, response.confidence)
        assertEquals("2027 user-provided details / 2026 brochure", response.sourceLabel)
        assertTrue(response.answer.contains("no 2027 venue details"))
        assertEquals(listOf(1), response.sourcePages)
    }

    @Test fun phraseVariationsResolveToTheSameEventFacts() {
        val first = repository.answer("When and where is CyberWeek Africa?")
        val second = repository.answer("What dates and venue are listed for the event?")
        assertEquals(first.answer, second.answer)
        assertEquals(first.sourcePages, second.sourcePages)
    }

    @Test fun eventThemeUsesSuppliedRoiWordingWithoutExpandingIt() {
        val response = repository.answer("What is the event theme?")
        assertEquals("The supplied 2027 event theme is ROI.", response.answer)
        assertFalse(response.answer.contains("return on investment", ignoreCase = true))
        assertTrue(response.sourcePages.isEmpty())
    }

    @Test fun sessionKeywordsAndDayFindThePublishedAgendaEntry() {
        val response = repository.answer("What time is the Cyber Threat Intelligence keynote on Day 1?")
        assertTrue(response.answer.contains(keynote.title))
        assertTrue(response.answer.contains("09:00â€“09:30"))
        assertEquals("Official programme", response.sourceLabel)
        assertEquals("keynote", response.action?.recordId)
    }

    @Test fun weekdayWordingFindsTheSameDayAgendaRows() {
        val response = repository.answer("What sessions are scheduled on Friday?")
        assertTrue(response.answer.contains(fridayConflictA.title))
        assertTrue(response.answer.contains("overlapping 11:15 entries"))
    }

    @Test fun keywordOnlyProgrammeMatchUsesMediumConfidenceAndSourceAttribution() {
        val response = repository.answer("Threat Intelligence keynote")
        assertTrue(response.answer.contains("Dr Amina Sample (KSG)"))
        assertEquals(AssistantConfidence.MEDIUM, response.confidence)
        assertEquals("Official programme", response.sourceLabel)
    }

    @Test fun namedSpeakerUsesDirectoryRecordAndRelatedSession() {
        val response = repository.answer("What is Dr Amina Sample's background?")
        assertTrue(response.answer.contains("Researcher at KSG"))
        assertTrue(response.answer.contains(keynote.title))
        assertEquals("Speaker directory", response.sourceLabel)
        assertEquals("amina", response.action?.recordId)
    }

    @Test fun partnerAnswerUsesExistingCatalogueAndClarifiesSponsorClassification() {
        val response = repository.answer("Is Kenya School of Government a sponsor?")
        assertTrue(response.answer.contains("listed as a partner"))
        assertEquals(listOf(1, 17), response.sourcePages)
        val sponsors = repository.answer("Which sponsors are listed?")
        assertTrue(sponsors.answer.contains("do not provide a separate sponsor list"))
        assertEquals("Partners & Sponsors", sponsors.sourceLabel)
    }

    @Test fun networkingAnswerUsesProgrammeRows() {
        val networking = session("net", 2, "Tea Break & Networking", "", "10:00â€“10:20", 10)
        val response = AssistantRepository(AssistantKnowledge(listOf(keynote, networking), listOf(speaker), listOf(partner))).answer("What networking sessions are scheduled on Day 2?")
        assertTrue(response.answer.contains(networking.title))
        assertFalse(response.answer.contains(keynote.title))
        assertEquals(AssistantActionType.OPEN_NETWORKING, response.action?.type)
    }

    @Test fun missingExhibitorInventoryAndUnsupportedTicketInfoStayCautious() {
        val exhibition = repository.answer("Who is exhibiting and where are the booths?")
        assertTrue(exhibition.answer.contains("does not list verified exhibitor names"))
        assertEquals("Exhibition information", exhibition.sourceLabel)
        val tickets = repository.answer("How much is a ticket?")
        assertEquals(AssistantConfidence.LOW, tickets.confidence)
        assertTrue(tickets.answer.contains("unavailable from the event materials"))
    }

    @Test fun unresolvedQuestionUsesLowConfidenceFallback() {
        val response = repository.answer("Will there be free parking and lunch options?")
        assertEquals(AssistantConfidence.LOW, response.confidence)
        assertEquals("No verified match", response.sourceLabel)
        assertTrue(response.answer.contains("unavailable from the event materials"))
    }

    @Test fun fridayConflictingSourceTimesAreFlaggedInsteadOfResolved() {
        val response = repository.answer("What sessions are scheduled on Day 4?")
        assertTrue(response.answer.contains(fridayConflictA.title))
        assertTrue(response.answer.contains(fridayConflictB.title))
        assertTrue(response.answer.contains("overlapping 11:15 entries"))
        assertEquals(AssistantConfidence.HIGH, response.confidence)
    }

    @Test fun unavailableAgendaSourceDoesNotInventSessions() {
        val response = AssistantRepository(AssistantKnowledge(emptyList(), listOf(speaker), listOf(partner), agendaSourceAvailable = false)).answer("What sessions are scheduled?")
        assertEquals(AssistantConfidence.LOW, response.confidence)
        assertTrue(response.answer.contains("couldn't load the Official programme"))
    }

    private fun session(id: String, day: Int, title: String, attribution: String, time: String, page: Int) = AgendaSession(
        id = id,
        dayIndex = day,
        date = LocalDate.of(2026, 10, 26 + day),
        sourcePage = page,
        publishedTime = time,
        start = time.take(5).let(LocalTime::parse),
        end = null,
        title = title,
        sourceAttribution = attribution,
        pillar = AgendaPillar("Published day theme"),
        type = SessionType.KEYNOTE
    )
}
