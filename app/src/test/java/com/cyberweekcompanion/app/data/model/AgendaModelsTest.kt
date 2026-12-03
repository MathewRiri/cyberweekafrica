package com.cyberweekcompanion.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class AgendaModelsTest {
    private fun session(
        id: String,
        day: Int,
        start: String,
        end: String,
        title: String,
        attribution: String = ""
    ) = AgendaSession(
        id = id,
        dayIndex = day,
        date = LocalDate.parse("2026-10-${(26 + day).toString().padStart(2, '0')}"),
        sourcePage = 7 + day,
        publishedTime = "$start–$end",
        start = LocalTime.parse(start),
        end = LocalTime.parse(end),
        title = title,
        sourceAttribution = attribution,
        pillar = cyberWeek2026Days[day - 1].theme,
        type = null
    )

    @Test
    fun exposesExactlyTheFourPublishedDays() {
        assertEquals(listOf(27, 28, 29, 30), cyberWeek2026Days.map { it.date.dayOfMonth })
        assertEquals(listOf("Tuesday", "Wednesday", "Thursday", "Friday"), cyberWeek2026Days.map { it.weekday })
    }

    @Test
    fun searchAndFiltersCombineAcrossProgrammeFields() {
        val sessions = listOf(
            session("one", 1, "09:00", "09:30", "Opening dialogue", "Amina K.",),
            session("two", 2, "09:00", "09:30", "Financial trust keynote", "Alex Oguda")
        )
        assertEquals(listOf("two"), filterAgendaSessions(sessions, AgendaFilters(query = "oguda", day = 2)).map { it.id })
        assertEquals(listOf("one"), filterAgendaSessions(sessions, AgendaFilters(query = "governance")).map { it.id })
        assertTrue(filterAgendaSessions(sessions, AgendaFilters(query = "not present")).isEmpty())
    }

    @Test
    fun savedSessionOverlapDetectionRejectsOnlySameDayOverlaps() {
        val saved = session("saved", 1, "10:00", "11:00", "Saved")
        assertTrue(hasTimeOverlap(session("overlap", 1, "10:30", "11:30", "Overlap"), listOf(saved)))
        assertFalse(hasTimeOverlap(session("adjacent", 1, "11:00", "11:30", "Adjacent"), listOf(saved)))
        assertFalse(hasTimeOverlap(session("other-day", 2, "10:30", "11:30", "Different day"), listOf(saved)))
    }

    @Test
    fun programmeStatusUsesPublishedDateAndTimes() {
        val session = session("featured", 1, "08:00", "08:45", "Arrival")
        val zone = ZoneId.of("Africa/Nairobi")
        assertEquals(ProgrammeStatus.UPCOMING, programmeStatus(session, ZonedDateTime.parse("2026-10-27T07:59:00+03:00[$zone]")))
        assertEquals(ProgrammeStatus.ONGOING, programmeStatus(session, ZonedDateTime.parse("2026-10-27T08:00:00+03:00[$zone]")))
        assertEquals(ProgrammeStatus.PAST, programmeStatus(session, ZonedDateTime.parse("2026-10-27T08:45:00+03:00[$zone]")))
        assertEquals(ProgrammeStatus.PAST, programmeStatus(session, ZonedDateTime.parse("2026-12-03T12:00:00+03:00[$zone]")))
    }

    @Test
    fun untimedProgrammeOnCurrentDayDoesNotInventAStatus() {
        val untimed = session("tbc", 1, "08:00", "08:45", "Arrival").copy(start = null, end = null)
        val now = ZonedDateTime.parse("2026-10-27T12:00:00+03:00[Africa/Nairobi]")
        assertEquals(ProgrammeStatus.TIME_UNSPECIFIED, programmeStatus(untimed, now))
    }
}
