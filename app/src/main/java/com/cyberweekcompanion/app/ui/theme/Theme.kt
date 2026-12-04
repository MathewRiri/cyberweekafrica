package com.cyberweekcompanion.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class CyberWeekStatusColors(val success: Color, val warning: Color, val error: Color)

val LocalCyberWeekStatusColors = staticCompositionLocalOf {
    CyberWeekStatusColors(
        success = CyberWeekPalette.PrimarySoft,
        warning = CyberWeekPalette.Warning,
        error = CyberWeekPalette.Error
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CyberWeekPalette.Primary,
    onPrimary = CyberWeekPalette.OnPrimary,
    primaryContainer = Color(0xFFE8E5DE),
    onPrimaryContainer = CyberWeekPalette.Primary,
    secondary = CyberWeekPalette.PrimarySoft,
    onSecondary = CyberWeekPalette.OnPrimary,
    secondaryContainer = Color(0xFFEFEBE4),
    onSecondaryContainer = CyberWeekPalette.OnSurface,
    tertiary = CyberWeekPalette.PrimarySoft,
    onTertiary = CyberWeekPalette.OnPrimary,
    tertiaryContainer = Color(0xFFEFEBE4),
    onTertiaryContainer = CyberWeekPalette.OnSurface,
    error = CyberWeekPalette.Error,
    onError = CyberWeekPalette.OnPrimary,
    background = CyberWeekPalette.Canvas,
    onBackground = CyberWeekPalette.OnSurface,
    surface = CyberWeekPalette.Surface,
    onSurface = CyberWeekPalette.OnSurface,
    surfaceVariant = CyberWeekPalette.CanvasAlt,
    onSurfaceVariant = CyberWeekPalette.OnSurfaceVariant,
    outline = CyberWeekPalette.OnSurfaceMuted,
    outlineVariant = CyberWeekPalette.ForestTint,
    inverseSurface = CyberWeekPalette.NavInk,
    inverseOnSurface = CyberWeekPalette.OnPrimary,
    inversePrimary = CyberWeekPalette.PrimarySoft
)

private val DarkColorScheme = darkColorScheme(
    primary = CyberWeekPalette.PrimaryDark,
    onPrimary = CyberWeekPalette.OnPrimaryDark,
    primaryContainer = Color(0xFF343531),
    onPrimaryContainer = CyberWeekPalette.PrimaryDark,
    secondary = CyberWeekPalette.PrimarySoftDark,
    onSecondary = CyberWeekPalette.OnPrimaryDark,
    secondaryContainer = Color(0xFF30312F),
    onSecondaryContainer = CyberWeekPalette.OnSurfaceDark,
    tertiary = CyberWeekPalette.PrimarySoftDark,
    onTertiary = CyberWeekPalette.OnPrimaryDark,
    tertiaryContainer = Color(0xFF30312F),
    onTertiaryContainer = CyberWeekPalette.OnSurfaceDark,
    error = CyberWeekPalette.ErrorDark,
    onError = Color(0xFF3D160E),
    background = CyberWeekPalette.CanvasDark,
    onBackground = CyberWeekPalette.OnSurfaceDark,
    surface = CyberWeekPalette.SurfaceDark,
    onSurface = CyberWeekPalette.OnSurfaceDark,
    surfaceVariant = CyberWeekPalette.CanvasAltDark,
    onSurfaceVariant = CyberWeekPalette.OnSurfaceVariantDark,
    outline = CyberWeekPalette.OnSurfaceMutedDark,
    outlineVariant = CyberWeekPalette.ForestTintDark,
    inverseSurface = CyberWeekPalette.Canvas,
    inverseOnSurface = CyberWeekPalette.OnSurface,
    inversePrimary = CyberWeekPalette.Primary
)

@Composable
fun CyberweekCompanionTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val statusColors = if (darkTheme) {
        CyberWeekStatusColors(
            success = CyberWeekPalette.PrimaryDark,
            warning = CyberWeekPalette.WarningDark,
            error = CyberWeekPalette.ErrorDark
        )
    } else {
        CyberWeekStatusColors(
            success = CyberWeekPalette.PrimarySoft,
            warning = CyberWeekPalette.Warning,
            error = CyberWeekPalette.Error
        )
    }

    CompositionLocalProvider(LocalCyberWeekStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = CyberWeekTypography,
            content = content
        )
    }
}
