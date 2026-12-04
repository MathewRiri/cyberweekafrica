package com.cyberweekcompanion.app.data.local

import android.content.Context
import com.cyberweekcompanion.app.data.model.PartnerCatalog
import com.cyberweekcompanion.app.data.model.PartnerCatalogParser

/** Reads the single verified, immutable partner directory bundled with the event companion. */
object PartnerCatalogSource {
    fun load(context: Context): PartnerCatalog = runCatching {
        val json = context.assets.open("cyberweek_2026_partners.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        PartnerCatalogParser.parse(json)
    }.getOrElse { PartnerCatalog(emptyList(), loadError = true) }
}
