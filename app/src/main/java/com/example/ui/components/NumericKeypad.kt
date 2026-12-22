package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.KeypadKey
import com.example.ui.theme.ConverterTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeypadButtonStyle {
    DIGIT,
    UTILITY,
    PRIMARY
}

@Composable
fun NumericKeypad(
    buttonHeight: Dp,
    canSaveToHistory: Boolean,
    onKeyPressed: (KeypadKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 10.dp
    val haptics = LocalHapticFeedback.current

    fun dispatchKey(key: KeypadKey) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onKeyPressed(key)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("numeric_keypad"),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        DigitRow(
            digits = listOf('1', '2', '3'),
            buttonHeight = buttonHeight,
            gap = gap,
            onDigitClick = { dispatchKey(KeypadKey.Digit(it)) }
        )
        DigitRow(
            digits = listOf('4', '5', '6'),
            buttonHeight = buttonHeight,
            gap = gap,
            onDigitClick = { dispatchKey(KeypadKey.Digit(it)) }
        )
        DigitRow(
            digits = listOf('7', '8', '9'),
            buttonHeight = buttonHeight,
            gap = gap,
            onDigitClick = { dispatchKey(KeypadKey.Digit(it)) }
        )

        // Row 4: .   0   ⌫
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            KeypadButton(
                label = stringResource(R.string.keypad_decimal),
                description = stringResource(R.string.keypad_decimal_cd),
                style = KeypadButtonStyle.UTILITY,
                height = buttonHeight,
                testTag = "keypad_decimal",
                onClick = { dispatchKey(KeypadKey.Decimal) },
                modifier = Modifier.weight(1f)
            )
            KeypadButton(
                label = "0",
                description = "0",
                style = KeypadButtonStyle.DIGIT,
                height = buttonHeight,
                testTag = "keypad_0",
                onClick = { dispatchKey(KeypadKey.Digit('0')) },
                modifier = Modifier.weight(1f)
            )
            KeypadButton(
                label = null,
                description = stringResource(R.string.keypad_backspace_cd),
                style = KeypadButtonStyle.UTILITY,
                height = buttonHeight,
                testTag = "keypad_backspace",
                onClick = { dispatchKey(KeypadKey.Backspace) },
                modifier = Modifier.weight(1f),
                iconContent = { tint ->
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.keypad_backspace_cd),
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
        }

        // Row 5: AC aligned strictly to col 1, = aligned strictly to cols 2–3
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columnWidth = (maxWidth - gap * 2) / 3f
            val equalsWidth = columnWidth * 2f + gap

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                KeypadButton(
                    label = stringResource(R.string.keypad_clear),
                    description = stringResource(R.string.keypad_clear_cd),
                    style = KeypadButtonStyle.UTILITY,
                    height = buttonHeight,
                    testTag = "keypad_clear",
                    onClick = { dispatchKey(KeypadKey.AllClear) },
                    modifier = Modifier.width(columnWidth)
                )
                KeypadButton(
                    label = stringResource(R.string.keypad_equals),
                    description = stringResource(R.string.keypad_equals_cd),
                    style = KeypadButtonStyle.PRIMARY,
                    height = buttonHeight,
                    isEmphasized = canSaveToHistory,
                    testTag = "keypad_equals",
                    onClick = { dispatchKey(KeypadKey.Equals) },
                    modifier = Modifier.width(equalsWidth)
                )
            }
        }
    }
}

@Composable
private fun DigitRow(
    digits: List<Char>,
    buttonHeight: Dp,
    gap: Dp,
    onDigitClick: (Char) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap)
    ) {
        digits.forEach { digit ->
            KeypadButton(
                label = digit.toString(),
                description = digit.toString(),
                style = KeypadButtonStyle.DIGIT,
                height = buttonHeight,
                testTag = "keypad_$digit",
                onClick = { onDigitClick(digit) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun KeypadButton(
    label: String?,
    description: String,
    style: KeypadButtonStyle,
    height: Dp,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmphasized: Boolean = true,
    iconContent: (@Composable (Color) -> Unit)? = null
) {
    val extendedColors = ConverterTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "keypad_button_scale"
    )

    val containerColor = when (style) {
        KeypadButtonStyle.DIGIT -> if (isPressed) extendedColors.utilityKeyPressed else extendedColors.secondarySurface
        KeypadButtonStyle.UTILITY -> if (isPressed) extendedColors.utilityKeyPressed else extendedColors.utilityKeySurface
        KeypadButtonStyle.PRIMARY -> when {
            isPressed -> extendedColors.primaryAccentPressed
            isEmphasized -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        }
    }

    val borderStroke = when (style) {
        KeypadButtonStyle.PRIMARY -> BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = if (isEmphasized) 0.8f else 0.35f)
        )
        KeypadButtonStyle.DIGIT -> BorderStroke(1.dp, extendedColors.borderSubtle)
        KeypadButtonStyle.UTILITY -> BorderStroke(1.dp, extendedColors.borderSubtle)
    }

    val contentColor = when (style) {
        KeypadButtonStyle.DIGIT -> MaterialTheme.colorScheme.onBackground
        KeypadButtonStyle.UTILITY -> if (label == ".") {
            MaterialTheme.colorScheme.onBackground
        } else {
            extendedColors.textMuted
        }
        KeypadButtonStyle.PRIMARY -> MaterialTheme.colorScheme.onPrimary.copy(
            alpha = if (isEmphasized) 1f else 0.8f
        )
    }

    val textStyle = when (style) {
        KeypadButtonStyle.DIGIT -> MaterialTheme.typography.labelLarge.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 22.sp
        )
        KeypadButtonStyle.UTILITY -> if (label == ".") {
            MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        } else {
            MaterialTheme.typography.titleMedium.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                letterSpacing = 0.8.sp
            )
        }
        KeypadButtonStyle.PRIMARY -> MaterialTheme.typography.labelLarge.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp
        )
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(height.coerceAtLeast(48.dp))
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = description }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor,
        border = borderStroke,
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (iconContent != null) {
                iconContent(contentColor)
            } else if (label != null) {
                Text(
                    text = label,
                    style = textStyle,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}
