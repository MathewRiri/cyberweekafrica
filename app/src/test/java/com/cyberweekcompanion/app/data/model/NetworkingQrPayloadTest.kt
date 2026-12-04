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

    @Test fun qrGenerationUsesTheLatestEditedProfileAndItsPublicFieldSelection() {
        val saved = NetworkingProfile("Amina Njeri", organisation = "Old organisation", email = "private@example.org", publicFields = setOf("fullName", "organisation"))
        val latestSaved = saved.copy(fullName = "Amina Wanjiku", organisation = "New organisation")
        val decoded = NetworkingQrPayload.decode(NetworkingQrPayload.encode(latestSaved))
        assertEquals("Amina Wanjiku", decoded.fullName)
        assertEquals("New organisation", decoded.organisation)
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
