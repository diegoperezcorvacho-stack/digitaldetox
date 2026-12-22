package com.tuusuario.digitaldetox

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterHdr
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlutterDash
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NaturePeople
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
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
        ),
        AvatarOption(
            id = "solar_phoenix",
            name = "Fénix Solar",
            description = "Renace cada día con energía renovada.",
            icon = Icons.Rounded.AutoAwesome,
            themeColor = Color(0xFFFFD700)
        ),
        AvatarOption(
            id = "zen_dragon",
            name = "Dragón Zen",
            description = "Poder interior bajo control absoluto.",
            icon = Icons.Rounded.Terrain,
            themeColor = Color(0xFFE63946)
        ),
        AvatarOption(
            id = "polar_star",
            name = "Estrella Polar",
            description = "Guía constante en la oscuridad digital.",
            icon = Icons.Rounded.NightsStay,
            themeColor = Color(0xFF457B9D)
        ),
        AvatarOption(
            id = "tranquil_wave",
            name = "Ola Tranquila",
            description = "Fluye sin esfuerzo lejos del ruido.",
            icon = Icons.Rounded.WaterDrop,
            themeColor = Color(0xFFA8DADC)
        ),
        AvatarOption(
            id = "forest_spirit",
            name = "Espíritu Bosque",
            description = "Conectado con la sabiduría de la naturaleza.",
            icon = Icons.Rounded.NaturePeople,
            themeColor = Color(0xFF40916C)
        ),
        AvatarOption(
            id = "focus_bolt",
            name = "Rayo de Enfoque",
            description = "Concentración instantánea y poderosa.",
            icon = Icons.Rounded.Bolt,
            themeColor = Color(0xFFFFE066)
        ),
        AvatarOption(
            id = "pure_diamond",
            name = "Diamante Puro",
            description = "Inquebrantable ante las distracciones.",
            icon = Icons.Rounded.Diamond,
            themeColor = Color(0xFFADE8F4)
        ),
        AvatarOption(
            id = "sun_guide",
            name = "Guía Solar",
            description = "Claridad y calidez en cada paso.",
            icon = Icons.Rounded.WbSunny,
            themeColor = Color(0xFFFB8500)
        ),
        AvatarOption(
            id = "mystic_luna",
            name = "Luna Mística",
            description = "Intuición y paz en la penumbra.",
            icon = Icons.Rounded.Brightness3,
            themeColor = Color(0xFF9B5DE5)
        ),
        AvatarOption(
            id = "swift_falcon",
            name = "Halcón Veloz",
            description = "Visión clara y acción precisa.",
            icon = Icons.Rounded.FlutterDash,
            themeColor = Color(0xFF3A86FF)
        ),
        AvatarOption(
            id = "crystal_butterfly",
            name = "Mariposa Cristal",
            description = "Transformación y ligereza del ser.",
            icon = Icons.Rounded.AutoAwesome,
            themeColor = Color(0xFFFF006E)
        ),
        AvatarOption(
            id = "steady_mountain",
            name = "Montaña Inmóvil",
            description = "Fortaleza ante cualquier tormenta digital.",
            icon = Icons.Rounded.FilterHdr,
            themeColor = Color(0xFF8338EC)
        ),
        AvatarOption(
            id = "eternal_flame",
            name = "Llama Eterna",
            description = "Pasión constante por el mundo real.",
            icon = Icons.Rounded.LocalFireDepartment,
            themeColor = Color(0xFFFFBE0B)
        ),
        AvatarOption(
            id = "soft_wind",
            name = "Viento Suave",
            description = "Libertad y frescura sin ataduras.",
            icon = Icons.Rounded.Air,
            themeColor = Color(0xFF00B4D8)
        ),
        AvatarOption(
            id = "light_warrior",
            name = "Guerrero de Luz",
            description = "Combate la distracción con claridad.",
            icon = Icons.Rounded.Flare,
            themeColor = Color(0xFFFFD166)
        ),
        AvatarOption(
            id = "oak_shield",
            name = "Escudo de Roble",
            description = "Protección sólida y natural.",
            icon = Icons.Rounded.Security,
            themeColor = Color(0xFF606C38)
        ),
        AvatarOption(
            id = "blue_bolt",
            name = "Rayo Azul",
            description = "Energía rápida y enfocada.",
            icon = Icons.Rounded.FlashOn,
            themeColor = Color(0xFF0077B6)
        ),
        AvatarOption(
            id = "pure_heart",
            name = "Corazón Puro",
            description = "Intenciones claras y bondadosas.",
            icon = Icons.Rounded.Favorite,
            themeColor = Color(0xFFEF476F)
        ),
        AvatarOption(
            id = "calm_anchor",
            name = "Ancla de Calma",
            description = "Firmeza en medio del mar digital.",
            icon = Icons.Rounded.Anchor,
            themeColor = Color(0xFF264653)
        ),
        AvatarOption(
            id = "iron_will",
            name = "Voluntad Férrea",
            description = "Disciplina inquebrantable.",
            icon = Icons.Rounded.FitnessCenter,
            themeColor = Color(0xFF457B9D)
        ),
        AvatarOption(
            id = "deep_ocean",
            name = "Océano Profundo",
            description = "Paz inmensa y misteriosa.",
            icon = Icons.Rounded.Pool,
            themeColor = Color(0xFF0077B6)
        ),
        AvatarOption(
            id = "spirit_wolf",
            name = "Espíritu Lobo",
            description = "Lealtad a uno mismo y a su manada.",
            icon = Icons.Rounded.Pets,
            themeColor = Color(0xFFBC6C25)
        ),
        AvatarOption(
            id = "golden_eagle",
            name = "Águila Dorada",
            description = "Visión desde las alturas.",
            icon = Icons.Rounded.Flight,
            themeColor = Color(0xFFD4A373)
        ),
        AvatarOption(
            id = "cloud_walker",
            name = "Caminante Nube",
            description = "Ligereza y perspectiva espiritual.",
            icon = Icons.Rounded.Cloud,
            themeColor = Color(0xFFCAF0F8)
        )
    )

    fun getById(id: String): AvatarOption {
        return AVATAR_LIST.find { it.id == id } ?: AVATAR_LIST.first()
    }
}
