package com.cyberweekcompanion.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExhibitionModelsTest {
    private val exhibitors = listOf(
        Exhibitor("a", "Northwind", "Cloud security tools", "Cybersecurity", "A12", "Hall A"),
        Exhibitor("b", "Baobab Labs", "Identity research", "Research", null, null)
    )

    @Test fun searchAndCategoryFiltersCombineAcrossPublishedFields() {
        assertEquals(listOf("Northwind"), filterExhibitors(exhibitors, "Hall A", "Cybersecurity").map { it.organisationName })
        assertEquals(listOf("Baobab Labs"), filterExhibitors(exhibitors, "identity", null).map { it.organisationName })
        assertTrue(filterExhibitors(exhibitors, "identity", "Cybersecurity").isEmpty())
        assertEquals(2, filterExhibitors(exhibitors, "", null).size)
    }

    @Test fun progressUsesOnlyTheEnteredPersonalStampInventory() {
        assertEquals(StampProgress(0, 0), stampProgress(0, 0))
        assertEquals(StampProgress(2, 3), stampProgress(3, 2))
        assertEquals(StampProgress(3, 3), stampProgress(3, 9))
    }

    @Test fun manualStampIdsAreStableNamespacedAndCaseInsensitive() {
        assertEquals(ExhibitionStampIds.forLabel(" Vendor Alpha "), ExhibitionStampIds.forLabel("vendor alpha"))
        assertNotEquals(ExhibitionStampIds.forLabel("Vendor Alpha"), ExhibitionStampIds.forLabel("Vendor Beta"))
        assertTrue(ExhibitionStampIds.forLabel("Vendor Alpha").startsWith("expo-stamp-v1-"))
    }
}
