package com.cyberweekcompanion.app.ui.theme

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class PrimaryPaletteTest {
    @Test fun lightPrimaryIsNearBlackWithReadableCreamContent() {
        assertTrue(CyberWeekPalette.Primary.luminance() < 0.1f)
        assertTrue(CyberWeekPalette.OnPrimary.luminance() > 0.8f)
    }

    @Test fun darkPrimaryReversesToLightInkForContrast() {
        assertTrue(CyberWeekPalette.PrimaryDark.luminance() > 0.75f)
        assertTrue(CyberWeekPalette.OnPrimaryDark.luminance() < 0.1f)
    }
}
