package com.cyberweekcompanion.app.ui.theme

import androidx.compose.ui.graphics.Color

/** Warm paper, near-black primary ink, and semantic tokens. */
object CyberWeekPalette {
    val Canvas = Color(0xFFF5F1EA)
    val CanvasAlt = Color(0xFFEFEAE1)
    val Surface = Color(0xFFFBF8F2)
    val OnSurface = Color(0xFF1F2A24)
    val OnSurfaceVariant = Color(0xFF5A6460)
    val OnSurfaceMuted = Color(0xFF8A938E)
    val Primary = Color(0xFF171916)
    val PrimarySoft = Color(0xFF343632)
    val OnPrimary = Color(0xFFF5F1EA)
    val Warning = Color(0xFFC89B3C)
    val Error = Color(0xFFB85A42)
    val NavInk = Color(0xF0171916)
    val NavInactive = Color(0x99F5F1EA)
    val ForestTint = Color(0x1A171916)
    val ForestTintSoft = Color(0x12171916)
    val Avatar = Color(0xFFE4DED3)
    val Shadow = Color(0x0A1F2A24)

    // Warm dark-mode surfaces use light primary ink for accessible contrast.
    val CanvasDark = Color(0xFF171D19)
    val CanvasAltDark = Color(0xFF202822)
    val SurfaceDark = Color(0xFF242C26)
    val OnSurfaceDark = Color(0xFFECE9E0)
    val OnSurfaceVariantDark = Color(0xFFBDC4BC)
    val OnSurfaceMutedDark = Color(0xFF9BA69D)
    val PrimaryDark = Color(0xFFE8E4DB)
    val PrimarySoftDark = Color(0xFFD1CCC2)
    val OnPrimaryDark = Color(0xFF171916)
    val WarningDark = Color(0xFFE3BD67)
    val ErrorDark = Color(0xFFE08D75)
    val ForestTintDark = Color(0x33E8E4DB)
    val ForestTintSoftDark = Color(0x1FD1CCC2)
    val AvatarDark = Color(0xFF454940)
    val ShadowDark = Color(0x14000000)
}

object CyberWeekSpacing {
    val xxs = 4
    val xs = 8
    val sm = 12
    val md = 16
    val lg = 24
    val xl = 32
    val gutter = 24
    val cardPadding = 20
    val sectionGap = 24
}

object CyberWeekCorners {
    val small = 6
    val medium = 12
    /** Shared corner radius for filled and tonal buttons. */
    val button = 12
    val large = 20
    val pill = 9999
}
