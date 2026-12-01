package com.tuusuario.digitaldetox

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AvatarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AvatarPreferencesRepository(application)

    private val _uiState = MutableStateFlow(AvatarState())
    val uiState: StateFlow<AvatarState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.avatarPreferencesFlow.collect { prefs ->
                _uiState.update { currentState ->
                    currentState.copy(
                        selectedAvatarId = prefs.avatarId,
                        avatarName = prefs.avatarName,
                        diasCompletados = prefs.diasCompletados
                    )
                }
            }
        }
    }

    fun selectAvatar(id: String) {
        _uiState.update { it.copy(selectedAvatarId = id) }
    }

    fun updateAvatarName(name: String) {
        _uiState.update { it.copy(avatarName = name) }
    }

    fun saveAvatarPreferences() {
        val current = _uiState.value
        viewModelScope.launch {
            repository.saveAvatarSelection(current.selectedAvatarId, current.avatarName)
            _uiState.update {
                it.copy(
                    isSaved = true,
                    snackbarMessage = "¡Avatar '${current.avatarName}' guardado con éxito!"
                )
            }
        }
    }

    fun simulateCompletedDay() {
        viewModelScope.launch {
            val oldLevel = _uiState.value.level
            repository.incrementDiasCompletados()
            val newDays = _uiState.value.diasCompletados + 1
            val newLevel = (newDays / 3) + 1

            val msg = if (newLevel > oldLevel) {
                "🎉 ¡SUBISTE DE NIVEL! Nivel $newLevel - (+100 XP)"
            } else {
                "⚡ ¡Día Detox completado! (+100 XP)"
            }

            _uiState.update {
                it.copy(
                    isSaved = true,
                    snackbarMessage = msg
                )
            }
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(isSaved = false, snackbarMessage = "") }
    }
}
