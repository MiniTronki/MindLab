package com.mindlab.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Difficulty(val label: String) {
    EASY("Fácil"),
    NORMAL("Normal"),
    HARD("Difícil")
}

data class AppSettings(
    val sound: Boolean = true,
    val vibration: Boolean = true,
    val difficulty: Difficulty = Difficulty.NORMAL
)

private val Context.settingsStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val soundKey = booleanPreferencesKey("sound")
    private val vibrationKey = booleanPreferencesKey("vibration")
    private val difficultyKey = stringPreferencesKey("difficulty")

    val settings: Flow<AppSettings> = context.settingsStore.data.map { prefs ->
        val difficulty = try {
            Difficulty.valueOf(prefs[difficultyKey] ?: Difficulty.NORMAL.name)
        } catch (e: IllegalArgumentException) {
            Difficulty.NORMAL
        }
        AppSettings(
            sound = prefs[soundKey] ?: true,
            vibration = prefs[vibrationKey] ?: true,
            difficulty = difficulty
        )
    }

    suspend fun setSound(value: Boolean) {
        context.settingsStore.edit { it[soundKey] = value }
    }

    suspend fun setVibration(value: Boolean) {
        context.settingsStore.edit { it[vibrationKey] = value }
    }

    suspend fun setDifficulty(value: Difficulty) {
        context.settingsStore.edit { it[difficultyKey] = value.name }
    }
}
