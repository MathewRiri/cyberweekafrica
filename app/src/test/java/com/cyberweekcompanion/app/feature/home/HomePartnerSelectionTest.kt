package com.cyberweekcompanion.app.feature.home

import com.cyberweekcompanion.app.data.model.PartnerCatalog
import com.cyberweekcompanion.app.data.model.PartnerRecord
import com.cyberweekcompanion.app.feature.home.components.selectHomePartners
import org.junit.Assert.assertEquals
import org.junit.Test

class HomePartnerSelectionTest {
    private fun record(id: String) = PartnerRecord(id, "Organisation $id", "Partner", null, null, emptyList(), listOf(1))

    @Test
    fun homeUsesAtMostThreeEntriesFromVerifiedCatalogueInCatalogueOrder() {
        val records = (1..5).map { record(it.toString()) }
        assertEquals(records.take(3), selectHomePartners(PartnerCatalog(records)))
    }

    @Test
    fun fewerThanThreeVerifiedEntriesArePreservedWithoutFillers() {
        val records = listOf(record("one"), record("two"))
        assertEquals(records, selectHomePartners(PartnerCatalog(records)))
    }

    @Test
    fun missingOrUnavailableSourceShowsNoPartnerRecords() {
        assertEquals(emptyList<PartnerRecord>(), selectHomePartners(PartnerCatalog.EMPTY))
        assertEquals(emptyList<PartnerRecord>(), selectHomePartners(PartnerCatalog(listOf(record("ignored")), loadError = true)))
    }
}
