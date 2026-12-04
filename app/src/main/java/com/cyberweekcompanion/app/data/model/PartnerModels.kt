package com.cyberweekcompanion.app.data.model

import com.google.gson.JsonParser
import java.util.Locale

data class PartnerSocialLink(val label: String, val url: String)

data class PartnerRecord(
    val id: String,
    val name: String,
    val category: String,
    val description: String?,
    val website: String?,
    val socialLinks: List<PartnerSocialLink>,
    val sourcePages: List<Int>,
    val sourceNote: String? = null
)

data class PartnerCatalog(val records: List<PartnerRecord>, val loadError: Boolean = false) {
    companion object { val EMPTY = PartnerCatalog(emptyList()) }
}

object PartnerCatalogParser {
    fun parse(json: String): PartnerCatalog {
        val rows = JsonParser.parseString(json).asJsonArray
        val records = rows.map { element ->
            require(element.isJsonObject) { "Partner rows must be objects." }
            val row = element.asJsonObject
            val id = row.get("id")?.asString?.trim().orEmpty()
            val name = row.get("name")?.asString?.trim().orEmpty()
            val category = row.get("category")?.asString?.trim().orEmpty()
            require(id.isNotBlank() && name.isNotBlank() && category.isNotBlank()) { "Partner id, name and category are required." }
            val pages = row.getAsJsonArray("sourcePages")?.map { it.asInt }.orEmpty()
            val links = row.getAsJsonArray("socialLinks")?.map { linkElement ->
                val link = linkElement.asJsonObject
                PartnerSocialLink(link.get("label").asString, link.get("url").asString)
            }.orEmpty()
            PartnerRecord(
                id = id,
                name = name,
                category = category,
                description = row.get("description")?.takeUnless { it.isJsonNull }?.asString,
                website = row.get("website")?.takeUnless { it.isJsonNull }?.asString,
                socialLinks = links,
                sourcePages = pages,
                sourceNote = row.get("sourceNote")?.takeUnless { it.isJsonNull }?.asString
            )
        }
        require(records.map { it.id }.distinct().size == records.size) { "Partner ids must be unique." }
        return PartnerCatalog(records)
    }
}

fun filterPartnerRecords(records: List<PartnerRecord>, query: String, category: String?): List<PartnerRecord> = records
    .asSequence()
    .filter { category == null || it.category == category }
    .filter { partner ->
        val term = query.trim()
        term.isBlank() || listOfNotNull(partner.name, partner.category, partner.description)
            .plus(partner.socialLinks.map { it.label })
            .any { it.contains(term, ignoreCase = true) }
    }
    .sortedBy { it.name.lowercase(Locale.ROOT) }
    .toList()

fun PartnerRecord.hasVerifiedLinks(): Boolean = website != null || socialLinks.isNotEmpty()
