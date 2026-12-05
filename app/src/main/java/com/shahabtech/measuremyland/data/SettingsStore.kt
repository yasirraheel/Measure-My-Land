package com.shahabtech.measuremyland.data

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "measure_settings")

/** Everything the app must remember between launches. Fully offline, no account. */
data class AppSettings(
    /** Square feet in one Marla: 272.25 (default) or 225, the two Pakistani standards. */
    val marlaSqFt: Double = 272.25,
    /** Warn on the Measure screen when live GPS accuracy is worse than this (meters). Recording is still allowed. */
    val accuracyThresholdM: Double = 2.0,
    /** system | light | dark */
    val themeMode: String = "system"
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val marlaSqFt = doublePreferencesKey("marla_sq_ft")
        val accuracyThresholdM = doublePreferencesKey("accuracy_threshold_m")
        val themeMode = stringPreferencesKey("theme_mode")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            marlaSqFt = p[Keys.marlaSqFt] ?: 272.25,
            accuracyThresholdM = p[Keys.accuracyThresholdM] ?: 2.0,
            themeMode = p[Keys.themeMode] ?: "system"
        )
    }

    suspend fun setMarlaSqFt(value: Double) = context.dataStore.edit { it[Keys.marlaSqFt] = value }
    suspend fun setAccuracyThresholdM(value: Double) = context.dataStore.edit { it[Keys.accuracyThresholdM] = value }
    suspend fun setThemeMode(mode: String) = context.dataStore.edit { it[Keys.themeMode] = mode }
}
