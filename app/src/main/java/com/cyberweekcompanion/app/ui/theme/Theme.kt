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

data class CyberWeekStatusColors(
    val success: Color,
    val warning: Color,
    val error: Color
)

val LocalCyberWeekStatusColors = staticCompositionLocalOf {
    CyberWeekStatusColors(
        success = CyberWeekPalette.Success,
        warning = CyberWeekPalette.Warning,
        error = CyberWeekPalette.Error
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CyberWeekPalette.Primary,
    onPrimary = Color.White,
    primaryContainer = CyberWeekPalette.Lavender,
    onPrimaryContainer = Color(0xFF24113F),
    secondary = CyberWeekPalette.Secondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAE2F4),
    onSecondaryContainer = Color(0xFF211A2B),
    tertiary = Color(0xFF70558C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF2DAFF),
    onTertiaryContainer = Color(0xFF29113D),
    error = CyberWeekPalette.Error,
    onError = Color.White,
    background = CyberWeekPalette.Background,
    onBackground = CyberWeekPalette.TextPrimary,
    surface = CyberWeekPalette.Surface,
    onSurface = CyberWeekPalette.TextPrimary,
    surfaceVariant = CyberWeekPalette.ElevatedSurface,
    onSurfaceVariant = CyberWeekPalette.TextSecondary,
    outline = Color(0xFF79727F),
    outlineVariant = CyberWeekPalette.Border,
    inverseSurface = Color(0xFF322F37),
    inverseOnSurface = Color(0xFFF4EFF7),
    inversePrimary = CyberWeekPalette.PrimaryDark
)

private val DarkColorScheme = darkColorScheme(
    primary = CyberWeekPalette.PrimaryDark,
    onPrimary = Color(0xFF39205F),
    primaryContainer = CyberWeekPalette.LavenderDark,
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = CyberWeekPalette.SecondaryDark,
    onSecondary = Color(0xFF352B4A),
    secondaryContainer = Color(0xFF3D334F),
    onSecondaryContainer = Color(0xFFEAE0F7),
    tertiary = Color(0xFFD7B9F0),
    onTertiary = Color(0xFF3D2853),
    tertiaryContainer = Color(0xFF513D68),
    onTertiaryContainer = Color(0xFFF0DBFF),
    error = CyberWeekPalette.ErrorDark,
    onError = Color(0xFF690005),
    background = CyberWeekPalette.BackgroundDark,
    onBackground = CyberWeekPalette.TextPrimaryDark,
    surface = CyberWeekPalette.SurfaceDark,
    onSurface = CyberWeekPalette.TextPrimaryDark,
    surfaceVariant = CyberWeekPalette.ElevatedSurfaceDark,
    onSurfaceVariant = CyberWeekPalette.TextSecondaryDark,
    outline = Color(0xFF938B99),
    outlineVariant = CyberWeekPalette.BorderDark,
    inverseSurface = Color(0xFFE9E1EF),
    inverseOnSurface = Color(0xFF322F37),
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
    val scheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) {
        CyberWeekStatusColors(
            success = CyberWeekPalette.SuccessDark,
            warning = CyberWeekPalette.WarningDark,
            error = CyberWeekPalette.ErrorDark
        )
    } else {
        CyberWeekStatusColors(
            success = CyberWeekPalette.Success,
            warning = CyberWeekPalette.Warning,
            error = CyberWeekPalette.Error
        )
    }

    CompositionLocalProvider(LocalCyberWeekStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = CyberWeekTypography,
            content = content
        )
    }
}
