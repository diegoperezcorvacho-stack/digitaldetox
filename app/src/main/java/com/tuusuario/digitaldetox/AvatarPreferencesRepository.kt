package com.tuusuario.digitaldetox

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.avatarDataStore: DataStore<Preferences> by preferencesDataStore(name = "avatar_preferences")

data class AvatarPreferences(
    val avatarId: String,
    val avatarName: String,
    val diasCompletados: Int,
    val rachaActual: Int,
    val escudosDisponibles: Int,
    val selectedFrameId: String,
    val selectedBackgroundId: String,
    val selectedTitleId: String,
    val moodName: String
)

class AvatarPreferencesRepository(private val context: Context) {

    companion object {
        private val KEY_AVATAR_ID = stringPreferencesKey("selected_avatar_id")
        private val KEY_AVATAR_NAME = stringPreferencesKey("avatar_name")
        private val KEY_DIAS_COMPLETADOS = intPreferencesKey("dias_completados")
        private val KEY_RACHA_ACTUAL = intPreferencesKey("racha_actual")
        private val KEY_ESCUDOS_DISPONIBLES = intPreferencesKey("escudos_disponibles")
        private val KEY_SELECTED_FRAME_ID = stringPreferencesKey("selected_frame_id")
        private val KEY_SELECTED_BACKGROUND_ID = stringPreferencesKey("selected_background_id")
        private val KEY_SELECTED_TITLE_ID = stringPreferencesKey("selected_title_id")
        private val KEY_AVATAR_MOOD = stringPreferencesKey("avatar_mood")
    }

    val avatarPreferencesFlow: Flow<AvatarPreferences> = context.avatarDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            AvatarPreferences(
                avatarId = prefs[KEY_AVATAR_ID] ?: "zen_monk",
                avatarName = prefs[KEY_AVATAR_NAME] ?: "Buscador Zen",
                diasCompletados = prefs[KEY_DIAS_COMPLETADOS] ?: 0,
                rachaActual = prefs[KEY_RACHA_ACTUAL] ?: 0,
                escudosDisponibles = prefs[KEY_ESCUDOS_DISPONIBLES] ?: 0,
                selectedFrameId = prefs[KEY_SELECTED_FRAME_ID] ?: "frame_basic",
                selectedBackgroundId = prefs[KEY_SELECTED_BACKGROUND_ID] ?: "bg_zen_light",
                selectedTitleId = prefs[KEY_SELECTED_TITLE_ID] ?: "init_silence",
                moodName = prefs[KEY_AVATAR_MOOD] ?: AvatarMood.ENERGIZADO.name
            )
        }

    suspend fun saveAvatarSelection(
        avatarId: String,
        avatarName: String,
        selectedFrameId: String,
        selectedBackgroundId: String,
        selectedTitleId: String
    ) {
        context.avatarDataStore.edit { prefs ->
            prefs[KEY_AVATAR_ID] = avatarId
            prefs[KEY_AVATAR_NAME] = avatarName
            prefs[KEY_SELECTED_FRAME_ID] = selectedFrameId
            prefs[KEY_SELECTED_BACKGROUND_ID] = selectedBackgroundId
            prefs[KEY_SELECTED_TITLE_ID] = selectedTitleId
        }
    }

    suspend fun updateStreakAndShields(
        diasCompletados: Int,
        rachaActual: Int,
        escudosDisponibles: Int,
        moodName: String
    ) {
        context.avatarDataStore.edit { prefs ->
            prefs[KEY_DIAS_COMPLETADOS] = diasCompletados
            prefs[KEY_RACHA_ACTUAL] = rachaActual
            prefs[KEY_ESCUDOS_DISPONIBLES] = escudosDisponibles
            prefs[KEY_AVATAR_MOOD] = moodName
        }
    }

    suspend fun updateMood(moodName: String) {
        context.avatarDataStore.edit { prefs ->
            prefs[KEY_AVATAR_MOOD] = moodName
        }
    }
}
