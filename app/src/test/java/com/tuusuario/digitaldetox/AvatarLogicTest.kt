package com.tuusuario.digitaldetox

import org.junit.Assert.assertEquals
import org.junit.Test

class AvatarLogicTest {

    @Test
    fun `level calculation is correct`() {
        val state0 = AvatarState(diasCompletados = 0)
        assertEquals(1, state0.level)

        val state2 = AvatarState(diasCompletados = 2)
        assertEquals(1, state2.level)

        val state3 = AvatarState(diasCompletados = 3)
        assertEquals(2, state3.level)

        val state6 = AvatarState(diasCompletados = 6)
        assertEquals(3, state6.level)
    }

    @Test
    fun `xp progress fraction is correct`() {
        val state = AvatarState(diasCompletados = 1) // 100 XP
        assertEquals(100f/300f, state.progressFraction, 0.01f)
    }

    @Test
    fun `tier name matches level`() {
        val stateLvl1 = AvatarState(diasCompletados = 0)
        assertEquals("Bronce", stateLvl1.tierName)

        val stateLvl3 = AvatarState(diasCompletados = 6) // Nivel 3
        assertEquals("Oro", stateLvl3.tierName)
    }
}
