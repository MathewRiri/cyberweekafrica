package com.cyberweekcompanion.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ButtonCornerRadiusTest {
    @Test
    fun sharedButtonCornerRadiusUsesTheExistingMediumControlRadius() {
        assertEquals(CyberWeekCorners.medium, CyberWeekCorners.button)
        assertEquals(12, CyberWeekCorners.button)
    }
}
