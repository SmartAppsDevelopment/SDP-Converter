package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.ConversionRecord
import com.example.domain.DpSdpConverter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val DATASTORE_NAME = "dp_to_sdp_history_prefs"
private val Context.historyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DATASTORE_NAME
)

interface ConversionHistoryRepository {
    val historyFlow: Flow<List<ConversionRecord>>
    val isDarkThemeFlow: Flow<Boolean>
    suspend fun saveConversion(dpValue: String, sdpValue: Long, timestampMillis: Long = System.currentTimeMillis())
    suspend fun clearHistory()
    suspend fun setDarkTheme(isDark: Boolean)
}

class DataStoreConversionHistoryRepository(
    context: Context
) : ConversionHistoryRepository {

    private val dataStore = context.applicationContext.historyDataStore

    private val safePreferencesFlow: Flow<Preferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    override val historyFlow: Flow<List<ConversionRecord>> = safePreferencesFlow
        .map { preferences ->
            decodeHistory(preferences[KEY_HISTORY_ENTRIES].orEmpty())
        }

    override val isDarkThemeFlow: Flow<Boolean> = safePreferencesFlow
        .map { preferences ->
            preferences[KEY_IS_DARK_THEME] ?: true
        }

    override suspend fun saveConversion(
        dpValue: String,
        sdpValue: Long,
        timestampMillis: Long
    ) {
        val normalizedDp = DpSdpConverter.normalizeDpString(dpValue)
        if (normalizedDp.isEmpty() || normalizedDp == "0") return

        dataStore.edit { preferences ->
            val current = decodeHistory(preferences[KEY_HISTORY_ENTRIES].orEmpty())
            val newRecord = ConversionRecord(
                id = "${timestampMillis}_${normalizedDp}",
                dpValue = normalizedDp,
                sdpValue = sdpValue,
                timestampMillis = timestampMillis
            )
            // Keep latest conversion first, deduplicate identical DP entries, and cap at 5 items.
            val updated = buildList {
                add(newRecord)
                current
                    .filterNot { it.dpValue == normalizedDp }
                    .forEach { add(it) }
            }.take(DpSdpConverter.MAX_HISTORY_ITEMS)

            preferences[KEY_HISTORY_ENTRIES] = encodeHistory(updated)
        }
    }

    override suspend fun clearHistory() {
        dataStore.edit { preferences ->
            preferences.remove(KEY_HISTORY_ENTRIES)
        }
    }

    override suspend fun setDarkTheme(isDark: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_IS_DARK_THEME] = isDark
        }
    }

    private fun encodeHistory(records: List<ConversionRecord>): String {
        return records.joinToString(separator = RECORD_SEPARATOR) { record ->
            "${record.dpValue}$FIELD_SEPARATOR${record.sdpValue}$FIELD_SEPARATOR${record.timestampMillis}"
        }
    }

    private fun decodeHistory(raw: String): List<ConversionRecord> {
        if (raw.isBlank()) return emptyList()
        return raw.split(RECORD_SEPARATOR)
            .mapNotNull { entry ->
                val parts = entry.split(FIELD_SEPARATOR)
                if (parts.size != 3) return@mapNotNull null
                val dp = DpSdpConverter.sanitizeInput(parts[0])
                val sdp = parts[1].toLongOrNull() ?: return@mapNotNull null
                val timestamp = parts[2].toLongOrNull() ?: return@mapNotNull null
                if (dp.isEmpty()) return@mapNotNull null
                ConversionRecord(
                    id = "${timestamp}_${dp}",
                    dpValue = dp,
                    sdpValue = sdp,
                    timestampMillis = timestamp
                )
            }
            .take(DpSdpConverter.MAX_HISTORY_ITEMS)
    }

    companion object {
        private val KEY_HISTORY_ENTRIES = stringPreferencesKey("conversion_history_entries")
        private val KEY_IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        private const val RECORD_SEPARATOR = "\n"
        private const val FIELD_SEPARATOR = "|"
    }
}
