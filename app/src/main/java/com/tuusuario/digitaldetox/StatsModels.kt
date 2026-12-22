package com.tuusuario.digitaldetox

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val isUnlocked: Boolean = false
)

object AchievementDefaults {
    val ACHIEVEMENTS = listOf(
        Achievement(
            "first_night",
            "Primera Noche",
            "Completa tu primera sesión de 8 horas",
            Icons.Rounded.Nightlight
        ),
        Achievement(
            "streak_3",
            "Racha de 3 Días",
            "Mantén la disciplina por 3 días seguidos",
            Icons.Rounded.LocalFireDepartment
        ),
        Achievement(
            "weekly_warrior",
            "Guerrero Semanal",
            "Una semana completa de desconexión",
            Icons.Rounded.DateRange
        ),
        Achievement(
            "iron_mind",
            "Mente de Hierro",
            "Completa 10 sesiones exitosas",
            Icons.Rounded.Psychology
        ),
        Achievement(
            "silence_master",
            "Maestro del Silencio",
            "Alcanza el Nivel 5",
            Icons.Rounded.AutoAwesome
        )
    )
}

data class DailyStat(
    val dayName: String, // Lun, Mar, etc.
    val hours: Float
)
