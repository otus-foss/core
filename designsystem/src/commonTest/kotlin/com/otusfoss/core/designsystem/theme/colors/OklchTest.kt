package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OklchTest {
    @Test
    fun aColorSurvivesTheRoundTrip() {
        listOf(Color(0xFFFFB8AC), Color(0xFFE12B2B), Color(0xFF3D6FE3), Color(0xFF07837F), Color.White, Color.Black)
            .forEach { assertEquals(it, oklchColor(it.toOklch()), "$it") }
    }

    @Test
    fun whiteHasFullLightnessAndNoChroma() {
        val white = Color.White.toOklch()
        assertTrue(abs(white.lightness - 1f) < 0.001f && white.chroma < 0.001f, "$white")
    }

    @Test
    fun aColorPastTheScreenLosesChromaButKeepsItsLightness() {
        val shown = oklchColor(Oklch(0.7f, 0.5f, 140f)).toOklch()
        assertTrue(abs(shown.lightness - 0.7f) < 0.01f, "$shown")
        assertTrue(shown.chroma < 0.5f, "$shown")
    }
}
