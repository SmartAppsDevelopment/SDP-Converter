package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.R

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal)
)

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal)
)

private val SafePlatformTextStyle = PlatformTextStyle(includeFontPadding = true)

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 48.sp,
        lineHeight = TextUnit.Unspecified,
        letterSpacing = (-1.0).sp,
        fontFeatureSettings = "tnum",
        platformStyle = SafePlatformTextStyle
    ),
    displayMedium = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 38.sp,
        lineHeight = TextUnit.Unspecified,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
        platformStyle = SafePlatformTextStyle
    ),
    headlineSmall = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = TextUnit.Unspecified,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum",
        platformStyle = SafePlatformTextStyle
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = TextUnit.Unspecified,
        letterSpacing = 0.2.sp,
        platformStyle = SafePlatformTextStyle
    ),
    bodyMedium = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = TextUnit.Unspecified,
        fontFeatureSettings = "tnum",
        platformStyle = SafePlatformTextStyle
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = TextUnit.Unspecified,
        letterSpacing = 0.1.sp,
        platformStyle = SafePlatformTextStyle
    ),
    labelLarge = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = TextUnit.Unspecified,
        fontFeatureSettings = "tnum",
        platformStyle = SafePlatformTextStyle
    ),
    labelMedium = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = TextUnit.Unspecified,
        letterSpacing = 1.2.sp,
        platformStyle = SafePlatformTextStyle
    ),
    labelSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = TextUnit.Unspecified,
        letterSpacing = 0.4.sp,
        platformStyle = SafePlatformTextStyle
    )
)
