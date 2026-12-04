package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.braille.InputMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.brailleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "braille_keyboard_prefs"
)

data class BrailleSettings(
    val mirrorMode: Boolean = false,
    val showDotNumbers: Boolean = true,
    val hapticEnabled: Boolean = true,
    val showLivePrediction: Boolean = true,
    val defaultMode: InputMode = InputMode.KOREAN,
)

class BraillePreferencesRepository(private val context: Context) {

    private object Keys {
        val MIRROR_MODE = booleanPreferencesKey("mirror_mode")
        val SHOW_DOT_NUMBERS = booleanPreferencesKey("show_dot_numbers")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SHOW_LIVE_PREDICTION = booleanPreferencesKey("show_live_prediction")
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
    }

    val settingsFlow: Flow<BrailleSettings> = context.brailleDataStore.data.map { prefs ->
        val modeName = prefs[Keys.DEFAULT_MODE] ?: InputMode.KOREAN.name
        val mode = InputMode.entries.firstOrNull { it.name == modeName } ?: InputMode.KOREAN
        BrailleSettings(
            mirrorMode = prefs[Keys.MIRROR_MODE] ?: false,
            showDotNumbers = prefs[Keys.SHOW_DOT_NUMBERS] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            showLivePrediction = prefs[Keys.SHOW_LIVE_PREDICTION] ?: true,
            defaultMode = mode,
        )
    }

    suspend fun setMirrorMode(enabled: Boolean) {
        context.brailleDataStore.edit { it[Keys.MIRROR_MODE] = enabled }
    }

    suspend fun setShowDotNumbers(enabled: Boolean) {
        context.brailleDataStore.edit { it[Keys.SHOW_DOT_NUMBERS] = enabled }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.brailleDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setShowLivePrediction(enabled: Boolean) {
        context.brailleDataStore.edit { it[Keys.SHOW_LIVE_PREDICTION] = enabled }
    }

    suspend fun setDefaultMode(mode: InputMode) {
        context.brailleDataStore.edit { it[Keys.DEFAULT_MODE] = mode.name }
    }
}
