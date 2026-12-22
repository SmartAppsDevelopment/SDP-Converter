package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ConversionDisplay
import com.example.ui.components.ConversionHistory
import com.example.ui.components.NumericKeypad
import com.example.ui.theme.ConverterTheme
import kotlinx.coroutines.launch

@Composable
fun ConverterScreen(
    viewModel: ConverterViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ConverterScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onKeyPressed = viewModel::onKeyPressed,
        onHistoryItemClick = viewModel::onHistoryItemSelected,
        onClearHistory = viewModel::onClearHistory,
        onToggleTheme = viewModel::onToggleTheme,
        onCopySdp = { sdpValue ->
            copyToClipboard(context = context, text = sdpValue)
            val message = context.getString(R.string.display_copied_snackbar, sdpValue)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )
            }
        },
        modifier = modifier
    )
}

@Composable
private fun ConverterScreenContent(
    uiState: ConverterUiState,
    snackbarHostState: SnackbarHostState,
    onKeyPressed: (KeypadKey) -> Unit,
    onHistoryItemClick: (com.example.domain.ConversionRecord) -> Unit,
    onClearHistory: () -> Unit,
    onToggleTheme: () -> Unit,
    onCopySdp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = ConverterTheme.spacing
    val extendedColors = ConverterTheme.colors

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("converter_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = extendedColors.secondarySurface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = MaterialTheme.shapes.small
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = spacing.md, vertical = spacing.sm)
            ) {
                val isCompactHeight = maxHeight < 680.dp
                val historyHeight = (maxHeight * if (isCompactHeight) 0.22f else 0.27f)
                    .coerceIn(124.dp, 224.dp)
                val keypadButtonHeight = (maxHeight * if (isCompactHeight) 0.068f else 0.074f)
                    .coerceIn(48.dp, 62.dp)

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Section 1: Conversion History (Top, independently scrollable)
                    ConversionHistory(
                        records = uiState.history,
                        onItemClick = onHistoryItemClick,
                        onClearAll = onClearHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(historyHeight)
                    )

                    // Section 2: Calculator Display (Middle, occupies remaining space)
                    ConversionDisplay(
                        inputDp = uiState.inputDp,
                        conversion = uiState.conversion,
                        lastSavedFeedbackId = uiState.lastSavedFeedbackId,
                        canCopyResult = uiState.canCopyResult,
                        isDarkTheme = uiState.isDarkTheme,
                        isCompactHeight = isCompactHeight,
                        onToggleTheme = onToggleTheme,
                        onCopySdp = onCopySdp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

                    // Section 3: Numeric Keypad (Bottom, permanently anchored)
                    NumericKeypad(
                        buttonHeight = keypadButtonHeight,
                        canSaveToHistory = uiState.canSaveToHistory,
                        onKeyPressed = onKeyPressed,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = ClipData.newPlainText("SDP Value", text)
    clipboard?.setPrimaryClip(clip)
}
