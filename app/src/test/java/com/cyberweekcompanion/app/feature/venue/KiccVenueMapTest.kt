package com.cyberweekcompanion.app.feature.venue

import org.junit.Assert.assertTrue
import org.junit.Test

class KiccVenueMapTest {
    @Test fun searchUsesOnlyTheVerifiedVenueNameAndStreetAddress() {
        assertTrue(KiccVenueMap.MAPS_SEARCH_URL.startsWith("https://www.google.com/maps/search/"))
        assertTrue(KiccVenueMap.MAPS_SEARCH_URL.contains("KICC%20Amphitheatre"))
        assertTrue(KiccVenueMap.MAPS_SEARCH_URL.contains("Harambee%20Avenue%2C%20Nairobi%2C%20Kenya"))
        assertTrue(KiccVenueMap.VENUE_NAME == "KICC Amphitheatre")
        assertTrue(KiccVenueMap.VERIFIED_ADDRESS == "Harambee Avenue, Nairobi, Kenya")
    }
}
