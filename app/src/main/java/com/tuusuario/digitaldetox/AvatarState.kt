package com.tuusuario.digitaldetox

import androidx.compose.ui.graphics.Color

data class AvatarState(
    val selectedAvatarId: String = "zen_monk",
    val avatarName: String = "Buscador Zen",
    val diasCompletados: Int = 0,
    val rachaActual: Int = 0,
    val escudosDisponibles: Int = 0,
    val selectedFrameId: String = "frame_basic",
    val selectedBackgroundId: String = "bg_zen_light",
    val selectedTitleId: String = "init_silence",
    val mood: AvatarMood = AvatarMood.ENERGIZADO,
    val isSaved: Boolean = false,
    val snackbarMessage: String = "",
    val levelUpPending: Boolean = false
) {
    val totalXp: Int get() = diasCompletados * 100

    // Cada 3 días completados (+300 XP) sube 1 Nivel
    val level: Int get() = (diasCompletados / 3) + 1

    val xpInCurrentLevel: Int get() = (diasCompletados % 3) * 100
    val xpRequiredForNextLevel: Int get() = 300

    val progressFraction: Float
        get() = (xpInCurrentLevel.toFloat() / xpRequiredForNextLevel.toFloat()).coerceIn(0f, 1f)

    val levelTitle: String
        get() = when (level) {
            1 -> "Novato Detox"
            2 -> "Aprendiz Zen"
            3 -> "Guardián Digital"
            4 -> "Maestro del Tiempo"
            else -> "Sabio de la Calma"
        }

    val tierName: String
        get() = when (level) {
            1 -> "Bronce"
            2 -> "Plata"
            3 -> "Oro"
            4 -> "Platino"
            else -> "Diamante"
        }

    val tierColor: Color
        get() = when (level) {
            1 -> Color(0xFFCD7F32) // Bronce
            2 -> Color(0xFFB0BEC5) // Plata
            3 -> Color(0xFFFFB74D) // Oro
            4 -> Color(0xFFBA68C8) // Platino
            else -> Color(0xFF4FC3F7) // Diamante
        }

    val currentFrame: AvatarFrame
        get() = AvatarFrameDefaults.getById(selectedFrameId)

    val currentBackground: AvatarBackground
        get() = AvatarBackgroundDefaults.getById(selectedBackgroundId)

    val currentAvatar: AvatarOption
        get() = AvatarDefaults.getById(selectedAvatarId)

    val currentTitle: AvatarTitle
        get() = AvatarTitleDefaults.getById(selectedTitleId)

    fun isFrameUnlocked(frame: AvatarFrame): Boolean = level >= frame.minLevelRequired

    fun isBackgroundUnlocked(bg: AvatarBackground): Boolean = level >= bg.minLevelRequired
}
