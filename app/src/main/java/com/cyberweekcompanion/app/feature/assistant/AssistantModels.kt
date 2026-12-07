package com.cyberweekcompanion.app.feature.assistant

import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.AgendaSpeaker
import com.cyberweekcompanion.app.data.model.Exhibitor
import com.cyberweekcompanion.app.data.model.PartnerRecord
import java.text.Normalizer
import java.util.Locale

enum class AssistantConfidence { HIGH, MEDIUM, LOW }
enum class AssistantActionType { OPEN_AGENDA, OPEN_AGENDA_SESSION, OPEN_SPEAKER, OPEN_PARTNERS, OPEN_EXHIBITION, OPEN_NETWORKING }

data class AssistantAction(val type: AssistantActionType, val recordId: String? = null, val label: String)

data class AssistantResponse(
    val answer: String,
    val confidence: AssistantConfidence,
    val sourceLabel: String,
    val sourcePages: List<Int> = emptyList(),
    val action: AssistantAction? = null,
    val suggestions: List<String> = emptyList()
)

data class AssistantKnowledge(
    val sessions: List<AgendaSession>,
    val speakers: List<AgendaSpeaker>,
    val partners: List<PartnerRecord>,
    val exhibitors: List<Exhibitor> = emptyList(),
    val partnerSourceAvailable: Boolean = true,
    val speakerSourceAvailable: Boolean = true,
    val agendaSourceAvailable: Boolean = true
)

class AssistantRepository(private val knowledge: AssistantKnowledge) {
    fun answer(question: String): AssistantResponse = AssistantMatcher(knowledge).match(question)
}

class AssistantMatcher(private val knowledge: AssistantKnowledge) {
    fun match(question: String): AssistantResponse {
        val query = normalize(question)
        if (query.isBlank()) return fallback()

        val namedSpeaker = knowledge.speakers.firstOrNull { normalize(it.fullName).let(query::contains) }
        if (namedSpeaker != null) return speakerAnswer(namedSpeaker)

        val namedPartner = knowledge.partners.firstOrNull { normalize(it.name).let(query::contains) }
        if (namedPartner != null) return partnerAnswer(namedPartner)

        if (listOf("register", "registration link", "ticket", "ticket price", "refund", "parking", "accommodation", "hotel", "flight", "contact details").any(query::contains)) return fallback()
        if (listOf("room", "hall", "floor", "facility", "facilities", "address", "directions").any(query::contains)) {
            return AssistantResponse("The brochure names KICC, Nairobi as the venue, but does not provide room, hall, floor, facility, street-address, or travel-direction details in the checked event content.", AssistantConfidence.HIGH, "Event information", listOf(1), AssistantAction(AssistantActionType.OPEN_AGENDA, label = "Browse the programme"))
        }

        val day = requestedDay(query)
        if (isNetworkingQuery(query)) return networkingAnswer(day)
        val selectedSessions = searchSessions(question, day)
        if (selectedSessions.isNotEmpty() && (hasSpecificProgrammeTerms(query) || containsTime(query))) {
            val exact = selectedSessions.any { query.contains(normalize(it.title)) || normalize(it.title).contains(query) }
            return sessionsAnswer(selectedSessions, day, if (day != null || containsTime(query) || exact) AssistantConfidence.HIGH else AssistantConfidence.MEDIUM)
        }

        if (isPartnerQuery(query)) return partnersAnswer(query)
        if (isExhibitionQuery(query)) return exhibitionAnswer(query)
        if (isSpeakerQuery(query)) return speakersAnswer(day)
        if (isEventFactsQuery(query)) return eventFactsAnswer(query)
        if (isGeneralArrangementQuery(query)) return arrangementsAnswer()

        if (isAgendaQuery(query) || day != null) {
            if (!knowledge.agendaSourceAvailable) return sourceUnavailable("Official programme")
            val matches = if (day != null) knowledge.sessions.filter { it.dayIndex == day }.take(5) else knowledge.sessions.take(5)
            if (matches.isNotEmpty()) return sessionsAnswer(matches, day, if (day != null) AssistantConfidence.HIGH else AssistantConfidence.MEDIUM)
        }

        val best = bestSessionMatch(question)
        if (best != null) return sessionsAnswer(listOf(best.first), best.first.dayIndex, best.second)
        return fallback()
    }

    private fun eventFactsAnswer(query: String): AssistantResponse {
        val answer = when {
            listOf("purpose", "goal", "aim", "why", "focus", "theme").any(query::contains) ->
                "The supplied 2027 event theme is ROI."
            listOf("about", "overview", "what is cyberweek", "what is cyber week").any(query::contains) ->
                "The supplied 2027 event details are ${com.cyberweekcompanion.app.data.model.CyberWeekEventIdentity.DATES}, with the theme ROI."
            else -> "The supplied event dates are ${com.cyberweekcompanion.app.data.model.CyberWeekEventIdentity.DATES}, with the theme ROI. The checked-in brochure lists KICC, Nairobi for the 2026 event; no 2027 venue details are available here."
        }
        val venueQuestion = listOf("venue", "kicc", "location", "where").any(query::contains)
        val sourceLabel = if (venueQuestion) "2027 user-provided details / 2026 brochure" else com.cyberweekcompanion.app.data.model.CyberWeekEventIdentity.SOURCE_LABEL
        val sourcePages = if (venueQuestion) listOf(1) else emptyList()
        return AssistantResponse(answer, AssistantConfidence.HIGH, sourceLabel, sourcePages, AssistantAction(AssistantActionType.OPEN_AGENDA, label = "Browse the programme"), listOf("What is the event theme?", "What sessions are scheduled?"))
    }

    private fun sessionsAnswer(sessions: List<AgendaSession>, day: Int?, confidence: AssistantConfidence): AssistantResponse {
        val lines = sessions.take(5).map { session ->
            val time = session.publishedTime.takeIf { it.isNotBlank() } ?: "Time not specified in the programme"
            val attribution = session.sourceAttribution.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
            "• $time: ${session.title}$attribution"
        }
        val scheduleNote = when {
            day == 4 -> " The printed Friday schedule includes out-of-order rows and overlapping 11:15 entries; confirm those timings with the organisers."
            day == 3 && sessions.any { it.start?.toString() == "10:40" } -> " The printed Thursday schedule has an overlap around 10:40; confirm the timing with the organisers."
            else -> ""
        }
        val pageList = sessions.map { it.sourcePage }.distinct().sorted()
        return AssistantResponse(
            "The official programme lists:\n${lines.joinToString("\n")}$scheduleNote",
            confidence,
            "Official programme",
            pageList,
            sessions.singleOrNull()?.let { AssistantAction(AssistantActionType.OPEN_AGENDA_SESSION, it.id, "Open this Agenda session") }
                ?: AssistantAction(AssistantActionType.OPEN_AGENDA, label = "Open Agenda"),
            listOf("Who is speaking?", "What networking sessions are scheduled?")
        )
    }

    private fun networkingAnswer(day: Int?): AssistantResponse {
        if (!knowledge.agendaSourceAvailable) return sourceUnavailable("Official programme")
        val sessions = knowledge.sessions.filter { it.title.contains("network", ignoreCase = true) && (day == null || it.dayIndex == day) }
        if (sessions.isEmpty()) return AssistantResponse(
            if (day == null) "I couldn't find networking-titled entries in the available programme." else "The available programme does not list networking-titled entries for Day $day.",
            AssistantConfidence.HIGH,
            "Official programme",
            action = AssistantAction(AssistantActionType.OPEN_AGENDA, label = "Browse the programme")
        )
        val lines = sessions.take(5).map { "• ${it.date}: ${it.publishedTime.ifBlank { "Time not specified" }} — ${it.title}" }
        return AssistantResponse(
            "The programme includes these networking entries:\n${lines.joinToString("\n")}${if (sessions.size > 5) "\nThere are more entries in the Agenda." else ""}",
            AssistantConfidence.HIGH,
            "Official programme",
            sessions.take(5).map { it.sourcePage }.distinct(),
            AssistantAction(AssistantActionType.OPEN_NETWORKING, label = "Open Networking"),
            listOf("What sessions are scheduled on Day 1?", "What exhibition information is available?")
        )
    }

    private fun partnersAnswer(query: String): AssistantResponse {
        if (!knowledge.partnerSourceAvailable) return sourceUnavailable("Partners & Sponsors")
        if (knowledge.partners.isEmpty()) return AssistantResponse("The checked event materials do not list verified partners or sponsors.", AssistantConfidence.HIGH, "Partners & Sponsors", listOf(1, 16, 17), AssistantAction(AssistantActionType.OPEN_PARTNERS, label = "Open Partners & Sponsors"))
        val isSponsorQuestion = query.contains("sponsor")
        val names = knowledge.partners.joinToString("; ") { it.name }
        val answer = if (isSponsorQuestion) {
            "The supplied materials identify these organisations as partners; they do not provide a separate sponsor list or sponsorship tiers. Listed partners: $names."
        } else "The source lists these CyberWeek Africa partners: $names."
        return AssistantResponse(answer, AssistantConfidence.HIGH, "Partners & Sponsors", knowledge.partners.flatMap { it.sourcePages }.distinct().sorted(), AssistantAction(AssistantActionType.OPEN_PARTNERS, label = "Open Partners & Sponsors"), listOf("Who is speaking?", "What exhibition information is available?"))
    }

    private fun partnerAnswer(partner: PartnerRecord): AssistantResponse = AssistantResponse(
        buildString {
            append(partner.name)
            append(" is listed as a partner.")
            partner.description?.let { append(" "); append(it) }
            if (partner.description == null) append(" A complete description is not available in the supplied source.")
            partner.sourceNote?.let { append(" Source note: "); append(it) }
        },
        AssistantConfidence.HIGH,
        "Partners & Sponsors",
        partner.sourcePages,
        AssistantAction(AssistantActionType.OPEN_PARTNERS, label = "Open Partners & Sponsors")
    )

    private fun exhibitionAnswer(query: String): AssistantResponse {
        if (knowledge.exhibitors.isNotEmpty()) {
            val names = knowledge.exhibitors.take(8).joinToString("; ") { it.organisationName }
            return AssistantResponse("The Exhibition Centre directory currently lists: $names.", AssistantConfidence.HIGH, "Exhibition directory", action = AssistantAction(AssistantActionType.OPEN_EXHIBITION, label = "Open Exhibition Centre"))
        }
        val answer = if (query.contains("stamp") || query.contains("prize") || query.contains("reward")) {
            "The brochure says to collect stamps from different vendors for a chance to win a laptop or tablet. It does not give the required stamp count, vendor list, validation method, or contest terms. The app's stamp collection is a local prototype and does not verify attendance or prize eligibility."
        } else "The source mentions an exhibition and a stamp activity, but does not list verified exhibitor names, booth details, or a map. The app's Exhibition Centre directory has no verified exhibitor entries."
        return AssistantResponse(answer, AssistantConfidence.HIGH, "Exhibition information", listOf(19), AssistantAction(AssistantActionType.OPEN_EXHIBITION, label = "Open Exhibition Centre"), listOf("Which partners are listed?", "What networking sessions are scheduled?"))
    }

    private fun speakersAnswer(day: Int? = null): AssistantResponse {
        if (!knowledge.speakerSourceAvailable) return sourceUnavailable("Speaker directory")
        if (day != null && knowledge.agendaSourceAvailable) {
            val entries = knowledge.sessions.filter { it.dayIndex == day && it.sourceAttribution.isNotBlank() }.take(5)
            if (entries.isNotEmpty()) {
                val detail = entries.joinToString("\n") { "• ${it.publishedTime.ifBlank { "Time not specified" }}: ${it.title} — ${it.sourceAttribution}" }
                return AssistantResponse("The programme prints these speaker/format attributions for Day $day:\n$detail. The brochure notes that some speaker-caption alignment is uncertain.", AssistantConfidence.MEDIUM, "Official programme", entries.map { it.sourcePage }.distinct(), AssistantAction(AssistantActionType.OPEN_AGENDA, label = "Open Day $day in Agenda"))
            }
        }
        if (knowledge.speakers.isEmpty()) return sourceUnavailable("Speaker directory")
        val names = knowledge.speakers.take(6).joinToString("; ") { it.fullName }
        return AssistantResponse("The speaker directory contains ${knowledge.speakers.size} names. A few listed speakers are: $names. The source provides captions for some entries, but not biographies.", AssistantConfidence.HIGH, "Speaker directory", listOf(4), AssistantAction(AssistantActionType.OPEN_SPEAKER, label = "Browse speaker profiles"), listOf("What sessions are scheduled?", "Who is speaking at a particular session?"))
    }

    private fun speakerAnswer(speaker: AgendaSpeaker): AssistantResponse {
        val profile = listOfNotNull(speaker.professionalTitle, speaker.organisation, speaker.sourceCaption).distinct().joinToString(" · ")
        val description = buildString {
            if (profile.isBlank()) append("The supplied directory does not provide a legible title, affiliation, or biography for this speaker.")
            else append("Published directory information: $profile. A biography is not available in the supplied source.")
            speaker.sourceReviewNote?.let { append(" Source note: "); append(it) }
        }
        val pageSessions = speaker.relatedSessionIds.mapNotNull { id -> knowledge.sessions.firstOrNull { it.id == id } }
        val related = pageSessions.take(3).joinToString("; ") { "${it.publishedTime}: ${it.title}" }
        return AssistantResponse(
            "${speaker.fullName}. $description${if (related.isNotBlank()) " Related programme entries: $related." else ""}",
            AssistantConfidence.HIGH,
            "Speaker directory",
            listOf(4) + pageSessions.map { it.sourcePage }.distinct(),
            AssistantAction(AssistantActionType.OPEN_SPEAKER, speaker.id, "Open speaker profile"),
            listOf("What sessions are scheduled?", "Who else is speaking?")
        )
    }

    private fun arrangementsAnswer() = AssistantResponse(
        "The brochure says the event aims to foster inclusion and diverse viewpoints, and that it has a code of conduct shared through its website and joining instructions. The code itself and further attendee policies are not included in the supplied text.",
        AssistantConfidence.HIGH,
        "Event information",
        listOf(18),
        suggestions = listOf("When and where is CyberWeek Africa?", "What sessions are scheduled?")
    )

    private fun searchSessions(question: String, day: Int?): List<AgendaSession> {
        if (!knowledge.agendaSourceAvailable) return emptyList()
        val query = normalize(question)
        val tokens = usefulTokens(query).filterNot { it in setOf("agenda", "session", "sessions", "programme", "program", "scheduled", "schedule", "day", "time", "happening", "start", "starts", "what", "which", "when", "does", "the", "on", "for", "at") }
        val withDay = day?.let { d -> knowledge.sessions.filter { it.dayIndex == d } } ?: knowledge.sessions
        val time = Regex("\\b([01]?\\d|2[0-3]):[0-5]\\d\\b").find(query)?.value
        if (time != null) {
            val exactTime = withDay.filter { it.start?.toString() == time || it.publishedTime.contains(time) }
            if (exactTime.isNotEmpty()) return exactTime.take(5)
        }
        if (tokens.isEmpty()) return emptyList()
        return withDay.map { session ->
            val haystack = normalize("${session.title} ${session.sourceAttribution} ${session.pillar.name}")
            val shared = tokens.count { it in usefulTokens(haystack) }
            session to (shared.toDouble() / tokens.size)
        }.filter { it.second >= 0.45 }.sortedWith(compareByDescending<Pair<AgendaSession, Double>> { it.second }.thenBy { it.first.date }.thenBy { it.first.start }).take(5).map { it.first }
    }

    private fun bestSessionMatch(question: String): Pair<AgendaSession, AssistantConfidence>? {
        if (!knowledge.agendaSourceAvailable) return null
        val query = normalize(question)
        val tokens = usefulTokens(query)
        val best = knowledge.sessions.map { session ->
            val title = normalize(session.title)
            val titleTokens = usefulTokens("${session.title} ${session.sourceAttribution}")
            val exact = title.isNotBlank() && query.contains(title)
            val score = if (exact) 1.0 else tokens.count { it in titleTokens }.toDouble() / tokens.size.coerceAtLeast(1)
            session to score
        }.maxByOrNull { it.second } ?: return null
        if (best.second < 0.45) return null
        return best.first to if (best.second >= 0.8) AssistantConfidence.HIGH else AssistantConfidence.MEDIUM
    }

    private fun requestedDay(query: String): Int? {
        val numeric = Regex("\\bday\\s*([1-4])\\b").find(query)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (numeric != null) return numeric
        val words = listOf("first" to 1, "second" to 2, "third" to 3, "fourth" to 4)
        words.firstOrNull { (word, _) -> query.contains("day $word") || query.contains("$word day") }?.second?.let { return it }
        val weekdays = listOf("tuesday" to 1, "wednesday" to 2, "thursday" to 3, "friday" to 4)
        weekdays.firstOrNull { query.contains(it.first) }?.second?.let { return it }
        return Regex("\\b(27|28|29|30)(?:st|nd|rd|th)?(?: october)?\\b").find(query)?.groupValues?.getOrNull(1)?.toIntOrNull()?.minus(26)
    }

    private fun hasSpecificProgrammeTerms(query: String) = isAgendaQuery(query) || usefulTokens(query).any { token -> knowledge.sessions.any { normalize(it.title).contains(token) } }
    private fun containsTime(query: String) = Regex("\\b([01]?\\d|2[0-3]):[0-5]\\d\\b").containsMatchIn(query)
    private fun isEventFactsQuery(q: String): Boolean {
        val eventContext = listOf("cyberweek", "cyber week", "event", "conference", "expo").any(q::contains)
        return listOf("venue", "kicc", "location", "theme", "purpose", "goal", "about", "overview", "what is cyberweek", "what is cyber week").any(q::contains) ||
            (eventContext && listOf("when", "date", "where").any(q::contains))
    }
    private fun isAgendaQuery(q: String) = listOf("agenda", "programme", "program", "session", "sessions", "keynote", "panel", "workshop", "talk", "time", "day ").any(q::contains)
    private fun isSpeakerQuery(q: String) = listOf("speaker", "speakers", "who is speaking", "who speaks", "presenter").any(q::contains)
    private fun isPartnerQuery(q: String) = listOf("partner", "partners", "sponsor", "sponsors").any(q::contains)
    private fun isExhibitionQuery(q: String) = listOf("exhibit", "exhibition", "vendor", "booth", "stamp", "prize", "map").any(q::contains)
    private fun isNetworkingQuery(q: String) = listOf("network", "networking", "mingle").any(q::contains)
    private fun isGeneralArrangementQuery(q: String) = listOf("inclusive", "inclusion", "safety", "conduct", "code of conduct", "arrangement").any(q::contains)

    private fun sourceUnavailable(source: String) = AssistantResponse("I couldn't load the $source data currently available on this device. Please try browsing that section directly.", AssistantConfidence.LOW, source)
    private fun fallback() = AssistantResponse("This question is unavailable from the event materials currently on this device. Check the relevant event section for published information; no answer is available here.", AssistantConfidence.LOW, "No verified match", action = AssistantAction(AssistantActionType.OPEN_AGENDA, label = "Open Agenda"), suggestions = listOf("When and where is CyberWeek Africa?", "What sessions are scheduled?", "Which partners are listed?"))

    private fun usefulTokens(text: String): Set<String> = normalize(text).split(' ').filter { it.length > 1 && it !in STOP_WORDS }.toSet()
    private fun normalize(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "").replace(Regex("[^a-z0-9: ]"), " ").replace(Regex("\\s+"), " ").trim()

    private companion object {
        val STOP_WORDS = setOf("a", "an", "and", "are", "as", "at", "be", "by", "can", "could", "do", "does", "for", "from", "how", "i", "in", "is", "it", "me", "of", "on", "or", "please", "tell", "that", "the", "this", "to", "was", "were", "what", "when", "where", "which", "who", "with")
    }
}
