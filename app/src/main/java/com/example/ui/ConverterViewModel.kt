package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ConversionHistoryRepository
import com.example.domain.ConversionRecord
import com.example.domain.DpSdpConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConverterViewModel(
    private val historyRepository: ConversionHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConverterUiState())
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            historyRepository.historyFlow.collect { records ->
                _uiState.update { current ->
                    current.copy(
                        history = records,
                        isHistoryLoaded = true
                    )
                }
            }
        }
        viewModelScope.launch {
            historyRepository.isDarkThemeFlow.collect { isDark ->
                _uiState.update { current ->
                    current.copy(isDarkTheme = isDark)
                }
            }
        }
    }

    fun onKeyPressed(key: KeypadKey) {
        when (key) {
            is KeypadKey.Digit -> updateInput { DpSdpConverter.appendDigit(it, key.value) }
            KeypadKey.Decimal -> updateInput { DpSdpConverter.appendDecimalPoint(it) }
            KeypadKey.Backspace -> updateInput { DpSdpConverter.deleteLastCharacter(it) }
            KeypadKey.AllClear -> updateInput { "" }
            KeypadKey.Equals -> onEqualsPressed()
        }
    }

    fun onHistoryItemSelected(record: ConversionRecord) {
        val restored = DpSdpConverter.sanitizeInput(record.dpValue)
        updateInput { restored }
    }

    fun onClearHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
        }
    }

    fun onToggleTheme() {
        val nextIsDark = !_uiState.value.isDarkTheme
        _uiState.update { current ->
            current.copy(isDarkTheme = nextIsDark)
        }
        viewModelScope.launch {
            historyRepository.setDarkTheme(nextIsDark)
        }
    }

    private fun updateInput(transform: (String) -> String) {
        _uiState.update { current ->
            val nextInput = transform(current.inputDp)
            if (nextInput == current.inputDp) {
                current
            } else {
                current.copy(
                    inputDp = nextInput,
                    conversion = DpSdpConverter.convert(nextInput)
                )
            }
        }
    }

    private fun onEqualsPressed() {
        val snapshot = _uiState.value
        if (!snapshot.canSaveToHistory) return

        val normalizedDp = snapshot.conversion.normalizedDp
        val roundedSdp = snapshot.conversion.roundedSdp

        _uiState.update { current ->
            current.copy(
                inputDp = normalizedDp,
                conversion = DpSdpConverter.convert(normalizedDp),
                lastSavedFeedbackId = System.currentTimeMillis()
            )
        }

        viewModelScope.launch {
            historyRepository.saveConversion(
                dpValue = normalizedDp,
                sdpValue = roundedSdp
            )
        }
    }

    class Factory(
        private val historyRepository: ConversionHistoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ConverterViewModel::class.java)) {
                return ConverterViewModel(historyRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
