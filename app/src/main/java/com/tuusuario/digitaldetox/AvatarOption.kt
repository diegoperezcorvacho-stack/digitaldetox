package com.tuusuario.digitaldetox

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class AvatarOption(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val themeColor: Color
)

object AvatarDefaults {
    val AVATAR_LIST = listOf(
        AvatarOption(
            id = "zen_monk",
            name = "Monje Zen",
            description = "Enfocado en la paz interior y el control mental.",
            icon = Icons.Default.SelfImprovement,
            themeColor = Color(0xFF52B788)
        ),
        AvatarOption(
            id = "mindful_cat",
            name = "Gato Consciente",
            description = "Tranquilo, observador y amante de la calma.",
            icon = Icons.Default.EmojiEmotions,
            themeColor = Color(0xFFF4A261)
        ),
        AvatarOption(
            id = "lotus_flower",
            name = "Flor de Loto",
            description = "Florece en medio de la distracción digital.",
            icon = Icons.Default.LocalFlorist,
            themeColor = Color(0xFFE76F51)
        ),
        AvatarOption(
            id = "digital_ninja",
            name = "Ninja Digital",
            description = "Esquiva notificaciones con agilidad y maestría.",
            icon = Icons.Default.Psychology,
            themeColor = Color(0xFF6C5CE7)
        ),
        AvatarOption(
            id = "cosmic_owl",
            name = "Búho Cósmico",
            description = "Sabio guardián de las horas nocturnas sin pantalla.",
            icon = Icons.Default.Bedtime,
            themeColor = Color(0xFF2A9D8F)
        ),
        AvatarOption(
            id = "peaceful_tree",
            name = "Árbol de Paz",
            description = "Raíces fuertes en el mundo real, inmune a pantallas.",
            icon = Icons.Default.Forest,
            themeColor = Color(0xFF2D6A4F)
        )
    )

    fun getById(id: String): AvatarOption {
        return AVATAR_LIST.find { it.id == id } ?: AVATAR_LIST.first()
    }
}
