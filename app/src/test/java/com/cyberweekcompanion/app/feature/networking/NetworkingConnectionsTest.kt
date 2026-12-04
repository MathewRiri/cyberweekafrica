package com.cyberweekcompanion.app.feature.networking

import com.cyberweekcompanion.app.data.local.ConnectionEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkingConnectionsTest {
    private val older = ConnectionEntity("older", "Amina Njeri", professionalTitle = "Analyst", organisation = "Kenya Lab", connectedAt = 10L)
    private val newer = ConnectionEntity("newer", "Peter Otieno", organisation = "Digital Trust", connectedAt = 20L)

    @Test fun filtersSavedConnectionFieldsAndSortsNewestFirst() {
        assertEquals(listOf(newer, older), filterAndSortConnections(listOf(older, newer), ""))
        assertEquals(listOf(older), filterAndSortConnections(listOf(older, newer), "Kenya"))
        assertEquals(listOf(older), filterAndSortConnections(listOf(older, newer), "analyst"))
        assertEquals(emptyList<ConnectionEntity>(), filterAndSortConnections(listOf(older, newer), "no match"))
    }
}
