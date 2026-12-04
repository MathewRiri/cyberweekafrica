package com.cyberweekcompanion.app.data.model

import com.cyberweekcompanion.app.data.local.ExhibitionStampEntity
import com.cyberweekcompanion.app.data.local.ExhibitorEntity
import java.security.MessageDigest
import java.util.Locale

data class Exhibitor(
    val id: String,
    val organisationName: String,
    val description: String? = null,
    val category: String? = null,
    val boothNumber: String? = null,
    val location: String? = null,
    val website: String? = null
)

fun ExhibitorEntity.toModel() = Exhibitor(exhibitorId, organisationName, description, category, boothNumber, location, website)

fun filterExhibitors(exhibitors: List<Exhibitor>, query: String, category: String?): List<Exhibitor> = exhibitors
    .filter { category == null || it.category == category }
    .filter { exhibitor ->
        val term = query.trim()
        term.isBlank() || listOfNotNull(exhibitor.organisationName, exhibitor.description, exhibitor.category,
            exhibitor.boothNumber, exhibitor.location).any { it.contains(term, ignoreCase = true) }
    }
    .sortedBy { it.organisationName.lowercase(Locale.ROOT) }

data class StampProgress(val collected: Int, val total: Int) {
    val fraction: Float get() = if (total == 0) 0f else collected.toFloat() / total
}

fun stampProgress(total: Int, collected: Int) = StampProgress(collected.coerceIn(0, total.coerceAtLeast(0)), total.coerceAtLeast(0))

object ExhibitionStampIds {
    /** Prefix keeps manual exhibition stamp identifiers separate from networking connection identifiers. */
    fun forLabel(label: String): String {
        val stable = label.trim().lowercase(Locale.ROOT)
        require(stable.isNotBlank()) { "Add a label for this stamp." }
        val digest = MessageDigest.getInstance("SHA-256").digest(stable.toByteArray(Charsets.UTF_8))
            .take(16).joinToString("") { "%02x".format(it) }
        return "expo-stamp-v1-$digest"
    }
}

fun stampNote(label: String, now: Long = System.currentTimeMillis()): ExhibitionStampEntity {
    val clean = label.trim()
    require(clean.isNotBlank() && clean.length <= 80) { "Stamp labels must be between 1 and 80 characters." }
    return ExhibitionStampEntity(ExhibitionStampIds.forLabel(clean), clean, now)
}
