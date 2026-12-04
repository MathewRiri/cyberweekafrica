package com.cyberweekcompanion.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PartnerModelsTest {
    @Test fun parsesPublishedFieldsAndAllowsUnavailableLinksAndDescription() {
        val catalog = PartnerCatalogParser.parse("""[{"id":"uni","name":"UNIVERISTY OF NAIROBI","category":"Partner","description":null,"website":null,"socialLinks":[],"sourcePages":[1],"sourceNote":"As printed"}]""")
        assertEquals(1, catalog.records.size)
        val record = catalog.records.single()
        assertEquals("Partner", record.category)
        assertTrue(record.website == null && record.socialLinks.isEmpty())
        assertEquals("UNIVERISTY OF NAIROBI", record.name)
        assertNull(record.description)
        assertEquals(listOf(1), record.sourcePages)
    }

    @Test fun queryAndCategoryFilteringCombine() {
        val rows = listOf(
            PartnerRecord("a", "Alpha Ministry", "Partner", "Digital policy", null, emptyList(), listOf(1)),
            PartnerRecord("b", "Beta Research", "Sponsor", "Digital research", null, emptyList(), listOf(2))
        )
        assertEquals(listOf("Alpha Ministry"), filterPartnerRecords(rows, "digital", "Partner").map { it.name })
        assertTrue(filterPartnerRecords(rows, "research", "Partner").isEmpty())
        assertEquals(2, filterPartnerRecords(rows, "", null).size)
    }

    @Test fun emptyAndNoMatchStatesHaveNoRecords() {
        val catalog = PartnerCatalogParser.parse("[]")
        assertTrue(catalog.records.isEmpty())
        assertFalse(catalog.loadError)
        assertTrue(filterPartnerRecords(catalog.records, "anything", null).isEmpty())
    }
}
