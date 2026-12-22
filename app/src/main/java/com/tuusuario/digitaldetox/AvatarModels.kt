package com.tuusuario.digitaldetox

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// 1. Estados de Ánimo Dinámicos del Avatar
enum class AvatarMood(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    ENERGIZADO(
        title = "Energizado",
        description = "¡Tu avatar está lleno de vitalidad y concentración hoy!",
        icon = Icons.Default.Bolt,
        accentColor = Color(0xFF10B981) // Emerald Green
    ),
    NEUTRAL(
        title = "En Calma",
        description = "Tu avatar se encuentra en equilibrio y tranquilidad.",
        icon = Icons.Default.SelfImprovement,
        accentColor = Color(0xFF6366F1) // Indigo
    ),
    CANSADO(
        title = "Necesita Respiro",
        description = "Tu avatar necesita un respiro libre de pantallas.",
        icon = Icons.Default.Bedtime,
        accentColor = Color(0xFFF59E0B) // Amber
    )
}

// 2. Marcos Decorativos desbloqueables por Nivel
data class AvatarFrame(
    val id: String,
    val name: String,
    val minLevelRequired: Int,
    val borderColor: Color,
    val borderWidth: Dp,
    val isGradient: Boolean = false
)

object AvatarFrameDefaults {
    val FRAME_LIST = listOf(
        AvatarFrame(
            id = "frame_basic",
            name = "Marco Básico",
            minLevelRequired = 1,
            borderColor = Color(0xFF94A3B8), // Slate Gray
            borderWidth = 3.dp
        ),
        AvatarFrame(
            id = "frame_forest",
            name = "Marco Bosque",
            minLevelRequired = 3,
            borderColor = Color(0xFF10B981), // Emerald Green
            borderWidth = 4.dp
        ),
        AvatarFrame(
            id = "frame_gold",
            name = "Marco Dorado",
            minLevelRequired = 5,
            borderColor = Color(0xFFF59E0B), // Gold Amber
            borderWidth = 5.dp
        ),
        AvatarFrame(
            id = "frame_zen_master",
            name = "Maestro Zen",
            minLevelRequired = 8,
            borderColor = Color(0xFF8B5CF6), // Royal Purple
            borderWidth = 6.dp,
            isGradient = true
        ),
        AvatarFrame(
            id = "frame_cosmic",
            name = "Cósmico",
            minLevelRequired = 12,
            borderColor = Color(0xFF1E293B),
            borderWidth = 7.dp
        ),
        AvatarFrame(
            id = "frame_legend",
            name = "Leyenda",
            minLevelRequired = 15,
            borderColor = Color(0xFFF43F5E),
            borderWidth = 8.dp
        )
    )

    fun getById(id: String): AvatarFrame {
        return FRAME_LIST.find { it.id == id } ?: FRAME_LIST.first()
    }
}

// 3. Fondos Relajantes desbloqueables por Nivel
data class AvatarBackground(
    val id: String,
    val name: String,
    val minLevelRequired: Int,
    val gradientColors: List<Color>
)

object AvatarBackgroundDefaults {
    val BACKGROUND_LIST = listOf(
        AvatarBackground(
            id = "bg_zen_light",
            name = "Zen Claro",
            minLevelRequired = 1,
            gradientColors = listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
        ),
        AvatarBackground(
            id = "bg_nature",
            name = "Naturaleza",
            minLevelRequired = 3,
            gradientColors = listOf(Color(0xFFE6F4EA), Color(0xFFA7F3D0))
        ),
        AvatarBackground(
            id = "bg_sunset",
            name = "Atardecer",
            minLevelRequired = 5,
            gradientColors = listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))
        ),
        AvatarBackground(
            id = "bg_aurora",
            name = "Aurora",
            minLevelRequired = 10,
            gradientColors = listOf(Color(0xFFDDD6FE), Color(0xFFA78BFA))
        )
    )

    fun getById(id: String): AvatarBackground {
        return BACKGROUND_LIST.find { it.id == id } ?: BACKGROUND_LIST.first()
    }
}
