package com.tuusuario.digitaldetox

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings_preferences")

data class AppSettings(
    val soundLevel: Int,
    val isDarkMode: Boolean,
    val isStrictMode: Boolean,
    val isNightReminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int
)

class SettingsRepository(private val context: Context) {

    private object PreferencesKeys {
        val SOUND_LEVEL = intPreferencesKey("sound_level")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val IS_STRICT_MODE = booleanPreferencesKey("is_strict_mode")
        val IS_NIGHT_REMINDER_ENABLED = booleanPreferencesKey("is_night_reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            AppSettings(
                soundLevel = preferences[PreferencesKeys.SOUND_LEVEL] ?: 75,
                isDarkMode = preferences[PreferencesKeys.IS_DARK_MODE] ?: true,
                isStrictMode = preferences[PreferencesKeys.IS_STRICT_MODE] ?: false,
                isNightReminderEnabled = preferences[PreferencesKeys.IS_NIGHT_REMINDER_ENABLED] ?: false,
                reminderHour = preferences[PreferencesKeys.REMINDER_HOUR] ?: 23,
                reminderMinute = preferences[PreferencesKeys.REMINDER_MINUTE] ?: 0
            )
        }

    suspend fun updateSoundLevel(level: Int) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_LEVEL] = level
        }
    }

    suspend fun updateDarkMode(isDark: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_DARK_MODE] = isDark
        }
    }

    suspend fun updateStrictMode(isStrict: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_STRICT_MODE] = isStrict
        }
    }

    suspend fun updateNightReminder(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_NIGHT_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun updateReminderTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.REMINDER_HOUR] = hour
            preferences[PreferencesKeys.REMINDER_MINUTE] = minute
        }
    }
}
