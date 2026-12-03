package com.cyberweekcompanion.app.data.local

import android.content.Context
import com.cyberweekcompanion.app.data.model.AgendaSession
import com.cyberweekcompanion.app.data.model.AgendaPillar
import com.cyberweekcompanion.app.data.model.SessionType
import org.json.JSONArray
import java.time.LocalDate
import java.time.LocalTime

/** Reads the immutable brochure transcription bundled as an app asset. */
object AgendaProgramSource {
    fun load(context: Context): List<AgendaSession> {
        val json = context.assets.open("cyberweek_2026_agenda.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val rows = JSONArray(json)
        return List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            AgendaSession(
                id = row.getString("id"),
                dayIndex = row.getInt("day"),
                date = LocalDate.parse(row.getString("date")),
                sourcePage = row.getInt("page"),
                publishedTime = row.getString("time"),
                start = row.optString("start").takeIf(String::isNotBlank)?.let(LocalTime::parse),
                end = row.optString("end").takeIf(String::isNotBlank)?.let(LocalTime::parse),
                title = row.getString("title"),
                sourceAttribution = row.optString("attribution"),
                pillar = AgendaPillar(row.getString("theme")),
                type = row.optString("kind").takeIf(String::isNotBlank)?.let(SessionType::valueOf)
            )
        }
    }
}
