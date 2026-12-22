package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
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

val ConverterShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class ConverterExtendedColors(
    val secondarySurface: Color = AppSecondarySurface,
    val utilityKeySurface: Color = UtilityKeySurface,
    val utilityKeyPressed: Color = UtilityKeyPressed,
    val primaryAccentPressed: Color = PrimaryAccentPressed,
    val resultAccent: Color = ResultAccent,
    val resultContainerTint: Color = ResultContainerTint,
    val primaryContainerTint: Color = PrimaryContainerTint,
    val borderSubtle: Color = SubtleBorder,
    val borderStrong: Color = ElevatedBorder,
    val textMuted: Color = TextSecondary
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

val LocalConverterColors = staticCompositionLocalOf { ConverterExtendedColors() }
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
fun DpToSdpTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalConverterColors provides ConverterExtendedColors(),
        LocalConverterSpacing provides ConverterSpacing()
    ) {
        MaterialTheme(
            colorScheme = ConverterDarkColorScheme,
            typography = AppTypography,
            shapes = ConverterShapes,
            content = content
        )
    }
}
