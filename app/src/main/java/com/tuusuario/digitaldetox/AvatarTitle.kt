package com.tuusuario.digitaldetox

data class AvatarTitle(
    val id: String,
    val name: String,
    val requiredLevel: Int
)

object AvatarTitleDefaults {
    val TITLES = listOf(
        AvatarTitle("init_silence", "Iniciado del Silencio", 1),
        AvatarTitle("zen_seeker", "Buscador Zen", 2),
        AvatarTitle("calm_walker", "Caminante de la Calma", 3),
        AvatarTitle("time_watcher", "Vigilante del Tiempo", 4),
        AvatarTitle("noise_tamer", "Domador del Ruido", 5),
        AvatarTitle("clear_mind", "Maestro de la Mente Clara", 6),
        AvatarTitle("balance_guardian", "Guardián del Equilibrio", 7),
        AvatarTitle("digital_sovereign", "Soberano Digital", 8),
        AvatarTitle("immutable_legend", "Leyenda Inmutable", 10)
    )

    fun getById(id: String): AvatarTitle {
        return TITLES.find { it.id == id } ?: TITLES[0]
    }
    
    fun getBestTitleForLevel(level: Int): AvatarTitle {
        return TITLES.filter { it.requiredLevel <= level }.maxByOrNull { it.requiredLevel } ?: TITLES[0]
    }
}
