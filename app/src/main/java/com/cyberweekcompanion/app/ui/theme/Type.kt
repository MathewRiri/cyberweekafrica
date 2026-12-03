package com.cyberweekcompanion.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.sp
import com.cyberweekcompanion.app.R

/** Bundled Inter variable font using the weights defined by the app's design rules. */
@OptIn(ExperimentalTextApi::class)
val Inter = FontFamily(
    Font(R.font.inter, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.inter, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.inter, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

private fun interStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
    trackingEm: Float = 0f
) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = (size * trackingEm).sp,
    fontFeatureSettings = "tnum, lnum"
)

/** Full Material 3 typography, mapped to Inter and the design document's role scale. */
val CyberWeekTypography = Typography(
    displayLarge = interStyle(88, 88, FontWeight.Medium, -0.04f),
    displayMedium = interStyle(42, 42, FontWeight.Medium, -0.04f),
    displaySmall = interStyle(26, 26, FontWeight.Medium, -0.04f),
    headlineLarge = interStyle(32, 40, FontWeight.Medium, -0.02f),
    headlineMedium = interStyle(26, 34, FontWeight.SemiBold, -0.02f),
    headlineSmall = interStyle(20, 26, FontWeight.SemiBold, -0.02f),
    titleLarge = interStyle(20, 26, FontWeight.SemiBold, -0.02f),
    titleMedium = interStyle(18, 25, FontWeight.SemiBold, -0.01f),
    titleSmall = interStyle(16, 24, FontWeight.SemiBold),
    bodyLarge = interStyle(18, 25, FontWeight.SemiBold, -0.01f),
    bodyMedium = interStyle(16, 24),
    bodySmall = interStyle(14, 20),
    labelLarge = interStyle(14, 20, FontWeight.Medium),
    labelMedium = interStyle(13, 16, FontWeight.SemiBold, 0.14f),
    labelSmall = interStyle(14, 20)
)
