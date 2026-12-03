package com.cyberweekcompanion.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.sp
import com.cyberweekcompanion.app.R

/** Bundled variable Manrope font; explicit variation settings keep each role's weight consistent. */
@OptIn(ExperimentalTextApi::class)
val Manrope = FontFamily(
    Font(R.font.manrope, weight = FontWeight.ExtraLight, variationSettings = FontVariation.Settings(FontVariation.weight(200))),
    Font(R.font.manrope, weight = FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))),
    Font(R.font.manrope, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.manrope, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.manrope, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.manrope, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.manrope, weight = FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800)))
)

private fun manropeStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
    letterSpacing: Int = 0
) = TextStyle(
    fontFamily = Manrope,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp
)

val CyberWeekTypography = Typography(
    displayLarge = manropeStyle(57, 64, FontWeight.Bold, -1),
    displayMedium = manropeStyle(45, 52, FontWeight.Bold),
    displaySmall = manropeStyle(36, 44, FontWeight.Bold),
    headlineLarge = manropeStyle(32, 40, FontWeight.Bold, -1),
    headlineMedium = manropeStyle(28, 36, FontWeight.SemiBold),
    headlineSmall = manropeStyle(24, 32, FontWeight.SemiBold),
    titleLarge = manropeStyle(22, 28, FontWeight.SemiBold),
    titleMedium = manropeStyle(16, 24, FontWeight.SemiBold, 1),
    titleSmall = manropeStyle(14, 20, FontWeight.SemiBold, 1),
    bodyLarge = manropeStyle(16, 24),
    bodyMedium = manropeStyle(14, 20),
    bodySmall = manropeStyle(12, 16),
    labelLarge = manropeStyle(14, 20, FontWeight.SemiBold),
    labelMedium = manropeStyle(12, 16, FontWeight.Medium, 1),
    labelSmall = manropeStyle(11, 16, FontWeight.Medium, 1)
)
