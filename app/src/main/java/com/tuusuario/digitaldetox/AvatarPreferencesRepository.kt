package com.tuusuario.digitaldetox

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.avatarDataStore: DataStore<Preferences> by preferencesDataStore(name = "avatar_preferences")

data class AvatarPreferences(
    val avatarId: String,
    val avatarName: String,
    val diasCompletados: Int
)

class AvatarPreferencesRepository(private val context: Context) {

    companion object {
        private val KEY_AVATAR_ID = stringPreferencesKey("selected_avatar_id")
        private val KEY_AVATAR_NAME = stringPreferencesKey("avatar_name")
        private val KEY_DIAS_COMPLETADOS = intPreferencesKey("dias_completados")
    }

    val avatarPreferencesFlow: Flow<AvatarPreferences> = context.avatarDataStore.data.map { prefs ->
        AvatarPreferences(
            avatarId = prefs[KEY_AVATAR_ID] ?: "zen_monk",
            avatarName = prefs[KEY_AVATAR_NAME] ?: "Buscador Zen",
            diasCompletados = prefs[KEY_DIAS_COMPLETADOS] ?: 0
        )
    }

    suspend fun saveAvatarSelection(avatarId: String, avatarName: String) {
        context.avatarDataStore.edit { prefs ->
            prefs[KEY_AVATAR_ID] = avatarId
            prefs[KEY_AVATAR_NAME] = avatarName
        }
    }

    suspend fun incrementDiasCompletados() {
        context.avatarDataStore.edit { prefs ->
            val current = prefs[KEY_DIAS_COMPLETADOS] ?: 0
            prefs[KEY_DIAS_COMPLETADOS] = current + 1
        }
    }

    suspend fun setDiasCompletados(days: Int) {
        context.avatarDataStore.edit { prefs ->
            prefs[KEY_DIAS_COMPLETADOS] = days
        }
    }
}
