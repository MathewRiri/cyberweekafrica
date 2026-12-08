package com.cyberweekcompanion.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppVersionTest {
    @Test fun userFacingVersionUsesCapitalVAndConfiguredReleaseName() {
        assertEquals("V1.1.16", formatAppVersion("1.1.16"))
        assertEquals("V1.1.16", formatAppVersion("V1.1.16"))
        assertEquals("VUnavailable", formatAppVersion(null))
    }
}
