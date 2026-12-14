package com.mindlab.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Difficulty(val label: String) {
    EASY("Fácil"),
    NORMAL("Normal"),
    HARD("Difícil")
}

enum class ThemeMode(val label: String) {
    DARK("Oscuro"),
    LIGHT("Claro"),
    SYSTEM("Sistema")
}

data class AppSettings(
    val sound: Boolean = true,
    val vibration: Boolean = true,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val theme: ThemeMode = ThemeMode.DARK,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20
)

private val Context.settingsStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val soundKey = booleanPreferencesKey("sound")
    private val vibrationKey = booleanPreferencesKey("vibration")
    private val difficultyKey = stringPreferencesKey("difficulty")
    private val themeKey = stringPreferencesKey("theme")
    private val reminderKey = booleanPreferencesKey("reminder_enabled")
    private val reminderHourKey = intPreferencesKey("reminder_hour")
    private val announcedKey = stringSetPreferencesKey("announced_achievements")
    private val achievementsInitKey = booleanPreferencesKey("achievements_initialized")

    val settings: Flow<AppSettings> = context.settingsStore.data.map { prefs ->
        val difficulty = try {
            Difficulty.valueOf(prefs[difficultyKey] ?: Difficulty.NORMAL.name)
        } catch (e: IllegalArgumentException) {
            Difficulty.NORMAL
        }
        val theme = try {
            ThemeMode.valueOf(prefs[themeKey] ?: ThemeMode.DARK.name)
        } catch (e: IllegalArgumentException) {
            ThemeMode.DARK
        }
        AppSettings(
            sound = prefs[soundKey] ?: true,
            vibration = prefs[vibrationKey] ?: true,
            difficulty = difficulty,
            theme = theme,
            reminderEnabled = prefs[reminderKey] ?: false,
            reminderHour = prefs[reminderHourKey] ?: 20
        )
    }

    /** Logros cuya notificación ya se mostró al usuario. */
    val announced: Flow<Set<String>> = context.settingsStore.data.map { it[announcedKey] ?: emptySet() }

    val achievementsInitialized: Flow<Boolean> = context.settingsStore.data.map { it[achievementsInitKey] ?: false }

    suspend fun setSound(value: Boolean) {
        context.settingsStore.edit { it[soundKey] = value }
    }

    suspend fun setVibration(value: Boolean) {
        context.settingsStore.edit { it[vibrationKey] = value }
    }

    suspend fun setDifficulty(value: Difficulty) {
        context.settingsStore.edit { it[difficultyKey] = value.name }
    }

    suspend fun setTheme(value: ThemeMode) {
        context.settingsStore.edit { it[themeKey] = value.name }
    }

    suspend fun setReminder(enabled: Boolean) {
        context.settingsStore.edit { it[reminderKey] = enabled }
    }

    suspend fun setReminderHour(hour: Int) {
        context.settingsStore.edit { it[reminderHourKey] = hour }
    }

    suspend fun markAnnounced(ids: Set<String>) {
        context.settingsStore.edit { it[announcedKey] = (it[announcedKey] ?: emptySet()) + ids }
    }

    suspend fun setAchievementsInitialized() {
        context.settingsStore.edit { it[achievementsInitKey] = true }
    }
}
