package com.cyberweekcompanion.app.data.model

import java.time.LocalDate
import java.time.LocalTime

data class EventDay(
    val index: Int,
    val date: LocalDate,
    val weekday: String,
    val theme: AgendaPillar
)

data class AgendaPillar(val name: String)

enum class SessionType(val label: String) {
    KEYNOTE("Keynote"), PLENARY("Plenary"), PANEL("Panel"), DEMONSTRATION("Demonstration"),
    BREAK("Break"), Q_AND_A("Q&A"), CEREMONY("Opening / closing")
}

data class AgendaSpeaker(
    val id: String,
    val fullName: String,
    val professionalTitle: String?,
    val organisation: String?,
    val sourceCaption: String?,
    val sourceReviewNote: String? = null,
    val biography: String? = null,
    val portraitReference: String? = null,
    val portraitAvailability: String,
    val relatedSessionIds: List<String> = emptyList()
)

data class AgendaSession(
    val id: String,
    val dayIndex: Int,
    val date: LocalDate,
    val sourcePage: Int,
    val publishedTime: String,
    val start: LocalTime?,
    val end: LocalTime?,
    val title: String,
    val sourceAttribution: String,
    val pillar: AgendaPillar,
    val type: SessionType?
)

enum class ProgrammeStatus(val label: String) {
    UPCOMING("Upcoming"), ONGOING("In progress"), PAST("Past"), TIME_UNSPECIFIED("Time not specified")
}

fun programmeStatus(
    session: AgendaSession,
    now: java.time.ZonedDateTime = java.time.ZonedDateTime.now(java.time.ZoneId.of("Africa/Nairobi"))
): ProgrammeStatus {
    val eventZone = java.time.ZoneId.of("Africa/Nairobi")
    val today = now.withZoneSameInstant(eventZone)
    if (session.date.isBefore(today.toLocalDate())) return ProgrammeStatus.PAST
    if (session.date.isAfter(today.toLocalDate())) return ProgrammeStatus.UPCOMING
    val start = session.start ?: return ProgrammeStatus.TIME_UNSPECIFIED
    val startsAt = session.date.atTime(start).atZone(eventZone)
    if (today.isBefore(startsAt)) return ProgrammeStatus.UPCOMING
    val endsAt = session.end?.let { session.date.atTime(it).atZone(eventZone) }
        ?: session.date.plusDays(1).atStartOfDay(eventZone)
    return if (today.isBefore(endsAt)) ProgrammeStatus.ONGOING else ProgrammeStatus.PAST
}

val cyberWeek2026Days = listOf(
    EventDay(1, LocalDate.parse("2026-10-27"), "Tuesday", AgendaPillar("Governance, National Security & Resilient Infrastructure")),
    EventDay(2, LocalDate.parse("2026-10-28"), "Wednesday", AgendaPillar("Financial Crime 360° & Digital Trust")),
    EventDay(3, LocalDate.parse("2026-10-29"), "Thursday", AgendaPillar("Innovation, Future Technologies & Africa’s Digital Agenda")),
    EventDay(4, LocalDate.parse("2026-10-30"), "Friday", AgendaPillar("Cybercrime, AI Governance, Privacy & Human Security"))
)

data class AgendaFilters(
    val query: String = "",
    val day: Int? = null,
    val pillar: String? = null,
    val type: SessionType? = null,
    val savedOnly: Boolean = false
)

fun filterAgendaSessions(
    sessions: List<AgendaSession>,
    filters: AgendaFilters,
    savedIds: Set<String> = emptySet()
): List<AgendaSession> = sessions.asSequence()
    .filter { filters.day == null || it.dayIndex == filters.day }
    .filter { filters.pillar == null || it.pillar.name == filters.pillar }
    .filter { filters.type == null || it.type == filters.type }
    .filter { !filters.savedOnly || it.id in savedIds }
    .filter {
        val query = filters.query.trim()
        query.isEmpty() || listOf(it.title, it.sourceAttribution, it.pillar.name, it.date.toString())
            .any { value -> value.contains(query, ignoreCase = true) }
    }
    .sortedWith(compareBy<AgendaSession>({ it.date }, { it.start ?: LocalTime.MAX }, { it.sourcePage }))
    .toList()

fun hasTimeOverlap(candidate: AgendaSession, saved: Collection<AgendaSession>): Boolean {
    val start = candidate.start ?: return false
    val end = candidate.end ?: return false
    return saved.any { other ->
        if (other.id == candidate.id || other.date != candidate.date || other.start == null || other.end == null) false
        else start < other.end && other.start < end
    }
}
