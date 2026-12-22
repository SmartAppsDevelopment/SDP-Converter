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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
    val dpFontSize = calculateAdaptiveDpFontSize(shownDp.length, isCompactHeight)
    val sdpText = conversion.roundedSdp.toString()
    val sdpFontSize = calculateAdaptiveSdpFontSize(sdpText.length, isCompactHeight)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = if (isCompactHeight) 6.dp else 10.dp)
            .testTag("conversion_display"),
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = shownDp,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = dpFontSize,
                        lineHeight = dpFontSize * 1.32f,
                        platformStyle = PlatformTextStyle(includeFontPadding = true)
                    ),
                    color = if (isEmptyInput) {
                        extendedColors.textMuted.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .alignByBaseline()
                        .testTag("dp_input_value")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (isCompactHeight) 28.dp else 34.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = if (isEmptyInput) 0.4f else 0.9f
                            )
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.display_dp_unit),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = if (isCompactHeight) 15.sp else 17.sp,
                        lineHeight = if (isCompactHeight) 20.sp else 24.sp
                    ),
                    color = extendedColors.textMuted,
                    modifier = Modifier.alignByBaseline()
                )
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 2.dp else 6.dp))

            Text(
                text = conversion.formulaText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = if (isCompactHeight) 13.sp else 15.sp,
                    lineHeight = if (isCompactHeight) 20.sp else 22.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = true)
                ),
                color = extendedColors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("formula_text")
            )
        }

        // Prominent SDP result container with generous vertical clearance to prevent glyph clipping
        Surface(
            modifier = Modifier
                .fillMaxWidth()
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
                        top = if (isCompactHeight) 10.dp else 14.dp,
                        bottom = if (isCompactHeight) 10.dp else 14.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                                else -> extendedColors.textMuted.copy(alpha = 0.38f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (!conversion.isZeroOrEmpty && conversion.exactSdpFormatted != sdpText) {
                        Text(
                            text = "≈ ${conversion.exactSdpFormatted}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            ),
                            color = extendedColors.textMuted,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = sdpText,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = sdpFontSize,
                            lineHeight = sdpFontSize * 1.35f,
                            platformStyle = PlatformTextStyle(includeFontPadding = true)
                        ),
                        color = if (conversion.isZeroOrEmpty) {
                            extendedColors.textMuted.copy(alpha = 0.6f)
                        } else {
                            extendedColors.resultAccent
                        },
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .alignByBaseline()
                            .padding(vertical = 2.dp)
                            .testTag("sdp_output_value")
                    )
                    Text(
                        text = stringResource(R.string.display_sdp_unit),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompactHeight) 14.sp else 16.sp,
                            lineHeight = if (isCompactHeight) 20.sp else 22.sp,
                            letterSpacing = 1.sp
                        ),
                        color = if (conversion.isZeroOrEmpty) {
                            extendedColors.textMuted.copy(alpha = 0.6f)
                        } else {
                            extendedColors.resultAccent.copy(alpha = 0.85f)
                        },
                        modifier = Modifier.alignByBaseline()
                    )
                }
            }
        }
    }
}

private fun calculateAdaptiveDpFontSize(length: Int, isCompact: Boolean): TextUnit {
    return when {
        length <= 5 -> if (isCompact) 40.sp else 50.sp
        length <= 8 -> if (isCompact) 32.sp else 40.sp
        else -> if (isCompact) 26.sp else 32.sp
    }
}

private fun calculateAdaptiveSdpFontSize(length: Int, isCompact: Boolean): TextUnit {
    return when {
        length <= 5 -> if (isCompact) 30.sp else 38.sp
        length <= 7 -> if (isCompact) 24.sp else 32.sp
        else -> if (isCompact) 20.sp else 26.sp
    }
}
