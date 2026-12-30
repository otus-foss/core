package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class SurfaceEdgeTest {
    private fun palette(
        page: Color,
        surface: Color,
    ) = OtusPalette.Otus.copy(bgRegular = page, bgDark = surface)

    @Test
    fun aSurfaceThatLooksLikeThePageGetsAnOutline() {
        val palette = palette(page = Color.Black, surface = Color(0xFF020202))
        assertEquals(palette.strokeBgDark, palette.surfaceEdge)
    }

    @Test
    fun aSurfaceThatStandsOutFromThePageHasNone() {
        val palette = palette(page = Color.White, surface = Color(0xFFF0F0F0))
        assertEquals(palette.bgDark, palette.surfaceEdge)
    }
}
