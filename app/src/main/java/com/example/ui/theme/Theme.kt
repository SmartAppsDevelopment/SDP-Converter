package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val ConverterDarkColorScheme = darkColorScheme(
    primary = PrimaryAccent,
    onPrimary = TextPrimary,
    primaryContainer = PrimaryContainerTint,
    onPrimaryContainer = TextPrimary,
    secondary = ResultAccent,
    onSecondary = AppBackground,
    secondaryContainer = ResultContainerTint,
    onSecondaryContainer = ResultAccent,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = AppSurface,
    onSurface = TextPrimary,
    surfaceVariant = AppSecondarySurface,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    outlineVariant = ElevatedBorder
)

private val ConverterLightColorScheme = lightColorScheme(
    primary = LightPrimaryAccent,
    onPrimary = LightSurface,
    primaryContainer = LightPrimaryContainerTint,
    onPrimaryContainer = LightPrimaryAccent,
    secondary = LightResultAccent,
    onSecondary = LightSurface,
    secondaryContainer = LightResultContainerTint,
    onSecondaryContainer = LightResultAccent,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSecondarySurface,
    onSurfaceVariant = LightTextSecondary,
    outline = LightSubtleBorder,
    outlineVariant = LightElevatedBorder
)

val ConverterShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class ConverterExtendedColors(
    val secondarySurface: Color,
    val utilityKeySurface: Color,
    val utilityKeyPressed: Color,
    val primaryAccentPressed: Color,
    val resultAccent: Color,
    val resultContainerTint: Color,
    val primaryContainerTint: Color,
    val borderSubtle: Color,
    val borderStrong: Color,
    val textMuted: Color
)

private val DarkExtendedColors = ConverterExtendedColors(
    secondarySurface = AppSecondarySurface,
    utilityKeySurface = UtilityKeySurface,
    utilityKeyPressed = UtilityKeyPressed,
    primaryAccentPressed = PrimaryAccentPressed,
    resultAccent = ResultAccent,
    resultContainerTint = ResultContainerTint,
    primaryContainerTint = PrimaryContainerTint,
    borderSubtle = SubtleBorder,
    borderStrong = ElevatedBorder,
    textMuted = TextSecondary
)

private val LightExtendedColors = ConverterExtendedColors(
    secondarySurface = LightSecondarySurface,
    utilityKeySurface = LightUtilityKeySurface,
    utilityKeyPressed = LightUtilityKeyPressed,
    primaryAccentPressed = LightPrimaryAccentPressed,
    resultAccent = LightResultAccent,
    resultContainerTint = LightResultContainerTint,
    primaryContainerTint = LightPrimaryContainerTint,
    borderSubtle = LightSubtleBorder,
    borderStrong = LightElevatedBorder,
    textMuted = LightTextSecondary
)

@Immutable
data class ConverterSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp
)

val LocalConverterColors = staticCompositionLocalOf { DarkExtendedColors }
val LocalConverterSpacing = staticCompositionLocalOf { ConverterSpacing() }

object ConverterTheme {
    val colors: ConverterExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalConverterColors.current

    val spacing: ConverterSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalConverterSpacing.current
}

@Composable
fun DpToSdpTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ConverterDarkColorScheme else ConverterLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalConverterColors provides extendedColors,
        LocalConverterSpacing provides ConverterSpacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = ConverterShapes,
            content = content
        )
    }
}
