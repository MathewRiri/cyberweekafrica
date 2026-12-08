package com.cyberweekcompanion.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountProfileConsistencyTest {
    @Test fun accountProfileRoundTripsThroughNetworkingStorageModel() {
        val edited = NetworkingProfile(
            fullName = "Njeri Wanjiku",
            professionalTitle = "Security analyst",
            organisation = "Example Institute",
            interests = "Threat intelligence",
            introduction = "Working on safer digital services.",
            email = "njeri@example.org",
            website = "https://example.org/njeri",
            publicFields = setOf("fullName", "professionalTitle", "organisation")
        )
        assertEquals(edited.copy(publicFields = edited.publicFields + "fullName"), edited.toEntity().toModel())
    }

    @Test fun qrAlwaysUsesLatestSavedFieldsAndNeverAddsPrivateValues() {
        val savedEdit = NetworkingProfile(
            fullName = "Njeri Wanjiku",
            professionalTitle = "Updated role",
            organisation = "Updated organisation",
            email = "private@example.org",
            introduction = "Private introduction",
            publicFields = setOf("fullName", "professionalTitle")
        ).toEntity().toModel()
        val payload = NetworkingQrPayload.encode(savedEdit)
        assertTrue(payload.contains("Updated role"))
        assertTrue(payload.contains("Njeri Wanjiku"))
        assertFalse(payload.contains("Updated organisation"))
        assertFalse(payload.contains("private@example.org"))
        assertFalse(payload.contains("Private introduction"))
    }

    @Test fun profilePresentationUsesOnlySavedFieldsAndKeepsUnselectedValuesPrivate() {
        val saved = NetworkingProfile(
            fullName = "Saved attendee",
            professionalTitle = "Saved role",
            organisation = "Saved organisation",
            email = "private@example.test",
            publicFields = setOf("fullName", "professionalTitle")
        ).toEntity().toModel()
        val shared = NetworkingQrPayload.encode(saved)
        assertTrue(shared.contains("Saved attendee"))
        assertTrue(shared.contains("Saved role"))
        assertFalse(shared.contains("Saved organisation"))
        assertFalse(shared.contains("private@example.test"))
    }
}
