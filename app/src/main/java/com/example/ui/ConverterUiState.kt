package com.example.ui

import androidx.compose.runtime.Immutable
import com.example.domain.ConversionRecord
import com.example.domain.ConversionResult
import com.example.domain.DpSdpConverter

@Immutable
data class ConverterUiState(
    val inputDp: String = "",
    val conversion: ConversionResult = DpSdpConverter.convert(""),
    val history: List<ConversionRecord> = emptyList(),
    val isHistoryLoaded: Boolean = false,
    val isDarkTheme: Boolean = true,
    val lastSavedFeedbackId: Long = 0L
) {
    val canSaveToHistory: Boolean
        get() = inputDp.isNotBlank() && !conversion.isZeroOrEmpty

    val canCopyResult: Boolean
        get() = inputDp.isNotBlank() && !conversion.isZeroOrEmpty
}

sealed interface KeypadKey {
    data class Digit(val value: Char) : KeypadKey
    data object Decimal : KeypadKey
    data object Backspace : KeypadKey
    data object AllClear : KeypadKey
    data object Equals : KeypadKey
}
