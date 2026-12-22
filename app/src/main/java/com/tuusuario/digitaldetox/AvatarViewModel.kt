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
                val loadedMood = try {
                    AvatarMood.valueOf(prefs.moodName)
                } catch (e: Exception) {
                    AvatarMood.ENERGIZADO
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        selectedAvatarId = prefs.avatarId,
                        avatarName = prefs.avatarName,
                        diasCompletados = prefs.diasCompletados,
                        rachaActual = prefs.rachaActual,
                        escudosDisponibles = prefs.escudosDisponibles,
                        selectedFrameId = prefs.selectedFrameId,
                        selectedBackgroundId = prefs.selectedBackgroundId,
                        mood = loadedMood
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

    fun selectFrame(frame: AvatarFrame) {
        val currentLevel = _uiState.value.level
        if (currentLevel >= frame.minLevelRequired) {
            _uiState.update { it.copy(selectedFrameId = frame.id) }
        } else {
            _uiState.update {
                it.copy(
                    isSaved = true,
                    snackbarMessage = "🔒 ' ${frame.name}' requiere Nivel ${frame.minLevelRequired}"
                )
            }
        }
    }

    fun selectBackground(bg: AvatarBackground) {
        val currentLevel = _uiState.value.level
        if (currentLevel >= bg.minLevelRequired) {
            _uiState.update { it.copy(selectedBackgroundId = bg.id) }
        } else {
            _uiState.update {
                it.copy(
                    isSaved = true,
                    snackbarMessage = "🔒 ' ${bg.name}' requiere Nivel ${bg.minLevelRequired}"
                )
            }
        }
    }

    fun cycleMood() {
        val moods = AvatarMood.entries
        val nextIndex = (moods.indexOf(_uiState.value.mood) + 1) % moods.size
        val newMood = moods[nextIndex]

        _uiState.update { it.copy(mood = newMood) }

        viewModelScope.launch {
            repository.updateMood(newMood.name)
        }
    }

    private var isSaving = false

    fun saveAvatarPreferences() {
        if (isSaving) return
        
        val current = _uiState.value
        if (current.avatarName.isBlank()) {
            _uiState.update { 
                it.copy(isSaved = true, snackbarMessage = "⚠️ El nombre no puede estar vacío") 
            }
            return
        }

        isSaving = true
        viewModelScope.launch {
            try {
                repository.saveAvatarSelection(
                    avatarId = current.selectedAvatarId,
                    avatarName = current.avatarName,
                    selectedFrameId = current.selectedFrameId,
                    selectedBackgroundId = current.selectedBackgroundId
                )
                _uiState.update {
                    it.copy(
                        isSaved = true,
                        snackbarMessage = "¡Personalización de '${current.avatarName}' guardada!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(isSaved = true, snackbarMessage = "❌ Error al guardar") 
                }
            } finally {
                isSaving = false
            }
        }
    }

    fun simulateCompletedDayWithStreak() {
        val current = _uiState.value
        val oldLevel = current.level
        val newDays = current.diasCompletados + 1
        val newStreak = current.rachaActual + 1
        val newLevel = (newDays / 3) + 1

        var newShields = current.escudosDisponibles
        var shieldAwarded = false

        if (newStreak % 7 == 0) {
            if (newShields < 3) {
                newShields++
                shieldAwarded = true
            }
        }

        val newMood = AvatarMood.ENERGIZADO

        viewModelScope.launch {
            repository.updateStreakAndShields(
                diasCompletados = newDays,
                rachaActual = newStreak,
                escudosDisponibles = newShields,
                moodName = newMood.name
            )

            if (newLevel > oldLevel) {
                NotificationHelper(getApplication()).showLevelUpNotification(current.avatarName, newLevel)
            }

            val msg = when {
                shieldAwarded -> "🛡️ ¡RACHA DE $newStreak DÍAS! Ganaste 1 Escudo de Descanso 🎉"
                newLevel > oldLevel -> "🎉 ¡SUBISTE DE NIVEL! Nivel $newLevel - Racha: $newStreak días"
                else -> "⚡ ¡Día Detox completado! Racha: $newStreak días (+100 XP)"
            }

            _uiState.update {
                it.copy(
                    isSaved = true,
                    snackbarMessage = msg
                )
            }
        }
    }

    fun simulateFailedDayWithShield() {
        val current = _uiState.value
        if (current.escudosDisponibles > 0) {
            val newShields = current.escudosDisponibles - 1
            val newMood = AvatarMood.CANSADO

            viewModelScope.launch {
                repository.updateStreakAndShields(
                    diasCompletados = current.diasCompletados,
                    rachaActual = current.rachaActual,
                    escudosDisponibles = newShields,
                    moodName = newMood.name
                )

                _uiState.update {
                    it.copy(
                        isSaved = true,
                        snackbarMessage = "🛡️ ¡ESCUDO ACTIVADO! Se consumió 1 escudo. Tu racha de ${current.rachaActual} días fue salvada."
                    )
                }
            }
        } else {
            val newMood = AvatarMood.CANSADO

            viewModelScope.launch {
                repository.updateStreakAndShields(
                    diasCompletados = current.diasCompletados,
                    rachaActual = 0,
                    escudosDisponibles = 0,
                    moodName = newMood.name
                )

                _uiState.update {
                    it.copy(
                        isSaved = true,
                        snackbarMessage = "💔 Sin escudos disponibles. Tu racha de ${current.rachaActual} días se ha reiniciado a 0."
                    )
                }
            }
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(isSaved = false, snackbarMessage = "") }
    }
}
