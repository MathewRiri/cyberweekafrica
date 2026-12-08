package com.cyberweekcompanion.app.data.model

import org.junit.Assert.*
import org.junit.Test
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatWriter
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader

class NetworkingQrPayloadTest {
    @Test fun sharesOnlyExplicitlySelectedFields() {
        val encoded = NetworkingQrPayload.encode(NetworkingProfile("Amina Njeri", organisation = "Example", email = "a@example.org", publicFields = setOf("fullName", "organisation")))
        assertTrue(encoded.contains("Amina Njeri"))
        assertTrue(encoded.contains("Example"))
        assertFalse(encoded.contains("a@example.org"))
        assertEquals("Example", NetworkingQrPayload.decode(encoded).organisation)
        assertEquals("", NetworkingQrPayload.decode(encoded).email)
    }

    @Test fun sharesOnlyApprovedSocialLinksAndKeepsOtherProfileFieldsPrivate() {
        val profile = NetworkingProfile(
            fullName = "Saved profile",
            email = "private@example.test",
            introduction = "Private bio",
            socialLinks = listOf("https://example.test/profile", "https://example.test/site"),
            publicFields = setOf("fullName", "socialLinks")
        )
        val payload = NetworkingQrPayload.encode(profile)
        assertTrue(payload.contains("https://example.test/profile"))
        assertFalse(payload.contains("private@example.test"))
        assertFalse(payload.contains("Private bio"))
        assertEquals(profile.socialLinks, NetworkingQrPayload.decode(payload).socialLinks)
    }

    @Test fun stillReadsExistingVersionOneWebsiteQrCodes() {
        val legacy = """{"type":"cyberweek-networking","version":1,"profile":{"fullName":"Saved name","website":"https://example.test/old"}}"""
        val decoded = NetworkingQrPayload.decode(legacy)
        assertEquals("https://example.test/old", decoded.website)
        assertEquals(listOf("https://example.test/old"), decoded.socialLinks)
    }

    @Test fun qrGenerationUsesTheLatestEditedProfileAndItsPublicFieldSelection() {
        val saved = NetworkingProfile("Amina Njeri", organisation = "Old organisation", email = "private@example.org", publicFields = setOf("fullName", "organisation"))
        val latestSaved = saved.copy(fullName = "Amina Wanjiku", organisation = "New organisation")
        val decoded = NetworkingQrPayload.decode(NetworkingQrPayload.encode(latestSaved))
        assertEquals("Amina Wanjiku", decoded.fullName)
        assertEquals("New organisation", decoded.organisation)
        assertEquals("", decoded.email)
    }

    @Test fun masterSwitchOffKeepsOnlyRequiredNameEvenForPreviouslyApprovedFields() {
        val profile = NetworkingProfile(
            fullName = "Saved profile",
            organisation = "Previously approved organisation",
            email = "private@example.test",
            publicFields = setOf("fullName", "organisation", "email"),
            shareAllFieldsInQr = false
        )
        val decoded = NetworkingQrPayload.decode(NetworkingQrPayload.encode(profile))
        assertEquals("Saved profile", decoded.fullName)
        assertEquals("", decoded.organisation)
        assertEquals("", decoded.email)
    }

    @Test fun masterSwitchOnSharesOnlyCompletedFieldsFromLatestSavedProfile() {
        val profile = NetworkingProfile(
            fullName = "Latest saved name",
            organisation = "Current organisation",
            email = "approved@example.test",
            introduction = "Current bio",
            website = "",
            socialLinks = listOf("https://social.example/profile", ""),
            publicFields = setOf("fullName"),
            shareAllFieldsInQr = true
        )
        val payload = NetworkingQrPayload.encode(profile)
        val decoded = NetworkingQrPayload.decode(payload)
        assertEquals("Current organisation", decoded.organisation)
        assertEquals("approved@example.test", decoded.email)
        assertEquals("Current bio", decoded.introduction)
        assertEquals(listOf("https://social.example/profile"), decoded.socialLinks)
        assertFalse(payload.contains("website\":\"\""))
        assertFalse(payload.contains("\"interests\":\"\""))
    }

    @Test fun legacyNullMasterChoiceRetainsOnlyExistingPerFieldApprovals() {
        val legacy = NetworkingProfile(
            fullName = "Legacy name",
            organisation = "Approved organisation",
            email = "private@example.test",
            publicFields = setOf("fullName", "organisation"),
            shareAllFieldsInQr = null
        )
        val decoded = NetworkingQrPayload.decode(NetworkingQrPayload.encode(legacy))
        assertEquals("Approved organisation", decoded.organisation)
        assertEquals("", decoded.email)
    }

    @Test fun rejectsMalformedUnsupportedAndUnknownFields() {
        listOf("not json", "{\"type\":\"other\",\"version\":1,\"profile\":{\"fullName\":\"A\"}}",
            "{\"type\":\"cyberweek-networking\",\"version\":99,\"profile\":{\"fullName\":\"A\"}}",
            "{\"type\":\"cyberweek-networking\",\"version\":1,\"profile\":{\"fullName\":\"A\",\"deviceId\":\"secret\"}}")
            .forEach { payload -> assertThrows(IllegalArgumentException::class.java) { NetworkingQrPayload.decode(payload) } }
    }

    @Test fun rejectsEmptyNamesAndInvalidLinks() {
        assertThrows(IllegalArgumentException::class.java) { NetworkingQrPayload.decode("{\"type\":\"cyberweek-networking\",\"version\":1,\"profile\":{\"fullName\":\" \"}}") }
        assertThrows(IllegalArgumentException::class.java) { NetworkingQrPayload.encode(NetworkingProfile("Name", website = "javascript:alert(1)", publicFields = setOf("fullName", "website"))) }
    }

    @Test fun generatedQrContainsTheVersionedSharePayload() {
        val payload = NetworkingQrPayload.encode(NetworkingProfile("Amina Njeri", organisation = "Example", publicFields = setOf("fullName", "organisation")))
        val size = 320
        val matrix = MultiFormatWriter().encode(payload, BarcodeFormat.QR_CODE, size, size)
        val luminance = ByteArray(size * size) { index ->
            if (matrix[index % size, index / size]) 0 else 0xFF.toByte()
        }
        val source = PlanarYUVLuminanceSource(luminance, size, size, 0, 0, size, size, false)
        assertEquals(payload, QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source))).text)
    }

    @Test fun rejectsProfilesThatExceedQrCapacity() {
        val profile = NetworkingProfile(
            fullName = "Name",
            professionalTitle = "T".repeat(1000),
            organisation = "O".repeat(1000),
            interests = "I".repeat(1000),
            introduction = "D".repeat(1000),
            publicFields = setOf("fullName", "professionalTitle", "organisation", "interests", "introduction")
        )
        assertThrows(IllegalArgumentException::class.java) { NetworkingQrPayload.encode(profile) }
    }
}
