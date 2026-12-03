package com.cyberweekcompanion.app.data.local

import android.content.Context
import com.cyberweekcompanion.app.data.model.AgendaSpeaker
import org.json.JSONArray

/** Reads page 4 speaker records and source-confirmed agenda session references. */
object SpeakerDirectorySource {
    fun load(context: Context): List<AgendaSpeaker> {
        val json = context.assets.open("cyberweek_2026_speakers.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val rows = JSONArray(json)
        return List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            val related = row.getJSONArray("relatedSessionIds")
            AgendaSpeaker(
                id = row.getString("id"),
                fullName = row.getString("fullName"),
                professionalTitle = row.optString("professionalTitle").takeIf(String::isNotBlank),
                organisation = row.optString("organisation").takeIf(String::isNotBlank),
                sourceCaption = row.optString("sourceCaption").takeIf(String::isNotBlank),
                sourceReviewNote = row.optString("sourceReviewNote").takeIf(String::isNotBlank),
                biography = row.optString("biography").takeIf(String::isNotBlank),
                portraitReference = row.optString("portraitReference").takeIf(String::isNotBlank),
                portraitAvailability = row.getString("portraitAvailability"),
                relatedSessionIds = List(related.length()) { related.getString(it) }
            )
        }
    }
}
