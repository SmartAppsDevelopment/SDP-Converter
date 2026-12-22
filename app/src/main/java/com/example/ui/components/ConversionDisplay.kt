package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ConversionResult
import com.example.ui.theme.ConverterTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay

@Composable
fun ConversionDisplay(
    inputDp: String,
    conversion: ConversionResult,
    lastSavedFeedbackId: Long,
    canCopyResult: Boolean,
    isDarkTheme: Boolean,
    isCompactHeight: Boolean,
    onToggleTheme: () -> Unit,
    onCopySdp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = ConverterTheme.colors
    val spacing = ConverterTheme.spacing
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)

    var showSavedBadge by remember { mutableStateOf(false) }
    var showCopiedBadge by remember { mutableStateOf(false) }

    LaunchedEffect(lastSavedFeedbackId) {
        if (lastSavedFeedbackId > 0L) {
            showSavedBadge = true
            delay(1300L)
            showSavedBadge = false
        }
    }

    LaunchedEffect(showCopiedBadge) {
        if (showCopiedBadge) {
            delay(1200L)
            showCopiedBadge = false
        }
    }

    val isEmptyInput = inputDp.isEmpty()
    val shownDp = if (isEmptyInput) "0" else inputDp
    val sdpText = conversion.roundedSdp.toString()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("conversion_display")
    ) {
        val availableHeight = maxHeight
        val isTight = isCompactHeight || availableHeight < 250.dp
        val isVeryTight = availableHeight < 200.dp

        val verticalPad = when {
            isVeryTight -> 2.dp
            isTight -> 6.dp
            else -> 10.dp
        }
        val cardVerticalPad = when {
            isVeryTight -> 8.dp
            isTight -> 10.dp
            else -> 14.dp
        }

        // Compute adaptive font sizes from BOTH available container height, digit count, and system fontScale
        // so the display & result glyphs can never overflow or clip at the bottom on any device.
        val dpFontSize = computeSafeDpFontSize(
            length = shownDp.length,
            availableHeight = availableHeight,
            fontScale = fontScale
        )
        val sdpFontSize = computeSafeSdpFontSize(
            length = sdpText.length,
            availableHeight = availableHeight,
            fontScale = fontScale
        )
        val safeLineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None
        )
        val safePlatformStyle = PlatformTextStyle(includeFontPadding = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = verticalPad),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top label row + transient saved pill + dark/light theme toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = stringResource(R.string.display_dp_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.textMuted
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AnimatedVisibility(
                        visible = showSavedBadge,
                        enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.9f),
                        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.95f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = extendedColors.primaryContainerTint,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(R.string.display_saved_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        AnimatedContent(
                            targetState = isDarkTheme,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(initialScale = 0.8f)) togetherWith
                                    (fadeOut(tween(140)) + scaleOut(targetScale = 0.8f))
                            },
                            label = "theme_icon_transition"
                        ) { currentlyDark ->
                            Icon(
                                imageVector = if (currentlyDark) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = stringResource(
                                    if (currentlyDark) {
                                        R.string.theme_switch_to_light_cd
                                    } else {
                                        R.string.theme_switch_to_dark_cd
                                    }
                                ),
                                tint = extendedColors.textMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Large right-aligned DP input + formula
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = shownDp,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = dpFontSize,
                            lineHeight = dpFontSize * 1.4f,
                            lineHeightStyle = safeLineHeightStyle,
                            platformStyle = safePlatformStyle
                        ),
                        color = if (isEmptyInput) {
                            extendedColors.textMuted.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .alignByBaseline()
                            .testTag("dp_input_value")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(if (isTight) 26.dp else 32.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                MaterialTheme.colorScheme.primary.copy(
                                    alpha = if (isEmptyInput) 0.45f else 0.9f
                                )
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.display_dp_unit),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = if (isTight) 15.sp else 17.sp,
                            lineHeight = TextUnit.Unspecified,
                            platformStyle = safePlatformStyle
                        ),
                        color = extendedColors.textMuted,
                        modifier = Modifier.alignByBaseline()
                    )
                }

                Spacer(modifier = Modifier.height(if (isVeryTight) 0.dp else 4.dp))

                Text(
                    text = conversion.formulaText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = if (isTight) 13.sp else 15.sp,
                        lineHeight = TextUnit.Unspecified,
                        platformStyle = safePlatformStyle
                    ),
                    color = extendedColors.textMuted,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.testTag("formula_text")
                )
            }

            // Prominent SDP result container with unconstrained height and safe font metrics
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("sdp_result_card"),
                shape = MaterialTheme.shapes.large,
                color = if (conversion.isZeroOrEmpty) {
                    MaterialTheme.colorScheme.surface
                } else {
                    extendedColors.resultContainerTint
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (conversion.isZeroOrEmpty) {
                        extendedColors.borderSubtle
                    } else {
                        extendedColors.resultAccent.copy(alpha = 0.35f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = spacing.xs,
                            end = spacing.md,
                            top = cardVerticalPad,
                            bottom = cardVerticalPad
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        IconButton(
                            onClick = {
                                onCopySdp(sdpText)
                                showCopiedBadge = true
                            },
                            enabled = canCopyResult,
                            modifier = Modifier.testTag("copy_sdp_button")
                        ) {
                            Icon(
                                imageVector = if (showCopiedBadge) {
                                    Icons.Rounded.Check
                                } else {
                                    Icons.Rounded.ContentCopy
                                },
                                contentDescription = stringResource(R.string.display_copy_cd),
                                tint = when {
                                    showCopiedBadge -> extendedColors.resultAccent
                                    canCopyResult -> extendedColors.resultAccent.copy(alpha = 0.85f)
                                    else -> extendedColors.textMuted.copy(alpha = 0.4f)
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        if (!conversion.isZeroOrEmpty && conversion.exactSdpFormatted != sdpText) {
                            Text(
                                text = "≈ ${conversion.exactSdpFormatted}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 12.sp,
                                    lineHeight = TextUnit.Unspecified,
                                    platformStyle = safePlatformStyle
                                ),
                                color = extendedColors.textMuted,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = sdpText,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = sdpFontSize,
                                lineHeight = sdpFontSize * 1.4f,
                                lineHeightStyle = safeLineHeightStyle,
                                platformStyle = safePlatformStyle
                            ),
                            color = if (conversion.isZeroOrEmpty) {
                                extendedColors.textMuted.copy(alpha = 0.65f)
                            } else {
                                extendedColors.resultAccent
                            },
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier
                                .alignByBaseline()
                                .testTag("sdp_output_value")
                        )
                        Text(
                            text = stringResource(R.string.display_sdp_unit),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = if (isTight) 14.sp else 16.sp,
                                lineHeight = TextUnit.Unspecified,
                                letterSpacing = 1.sp,
                                platformStyle = safePlatformStyle
                            ),
                            color = if (conversion.isZeroOrEmpty) {
                                extendedColors.textMuted.copy(alpha = 0.65f)
                            } else {
                                extendedColors.resultAccent.copy(alpha = 0.85f)
                            },
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                }
            }
        }
    }
}

private fun computeSafeDpFontSize(
    length: Int,
    availableHeight: Dp,
    fontScale: Float
): TextUnit {
    val baseSp = when {
        length <= 5 -> when {
            availableHeight < 200.dp -> 30f
            availableHeight < 250.dp -> 38f
            else -> 48f
        }
        length <= 8 -> when {
            availableHeight < 200.dp -> 24f
            availableHeight < 250.dp -> 30f
            else -> 38f
        }
        else -> when {
            availableHeight < 200.dp -> 20f
            availableHeight < 250.dp -> 24f
            else -> 30f
        }
    }
    return (baseSp / fontScale.coerceAtMost(1.35f)).coerceAtLeast(18f).sp
}

private fun computeSafeSdpFontSize(
    length: Int,
    availableHeight: Dp,
    fontScale: Float
): TextUnit {
    val baseSp = when {
        length <= 5 -> when {
            availableHeight < 200.dp -> 24f
            availableHeight < 250.dp -> 30f
            else -> 38f
        }
        length <= 7 -> when {
            availableHeight < 200.dp -> 20f
            availableHeight < 250.dp -> 25f
            else -> 31f
        }
        else -> when {
            availableHeight < 200.dp -> 18f
            availableHeight < 250.dp -> 21f
            else -> 25f
        }
    }
    return (baseSp / fontScale.coerceAtMost(1.35f)).coerceAtLeast(16f).sp
}
