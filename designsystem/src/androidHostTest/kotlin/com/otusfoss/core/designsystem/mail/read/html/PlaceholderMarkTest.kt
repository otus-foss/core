package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlaceholderMarkTest {
    @Test
    fun aBlockedImageShowsTheHiddenImageSymbol() {
        val symbol = File("src/commonMain/composeResources/drawable/symbol_hide_image.xml").readText()
        val paths = Regex("""pathData="([^"]+)"""").findAll(symbol).map { it.groupValues[1] }.toList()

        val style = placeholderStyle(OtusPalette.Otus, newRenderKey())

        assertEquals(2, paths.size)
        paths.forEach { assertTrue(it in style, "The mark lacks the path ${it.take(PREVIEW)}") }
    }

    private companion object {
        const val PREVIEW = 40
    }
}
