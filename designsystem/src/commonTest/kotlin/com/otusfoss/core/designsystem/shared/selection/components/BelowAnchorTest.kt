package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BelowAnchorTest {
    private val position = BelowAnchor(alignEnd = false, gap = GAP, edge = EDGE, minRoom = 160, top = STATUS_BAR)

    @Test
    fun aListAboveItsFieldStaysBelowTheStatusBar() {
        placeAt(fieldTop = 500, height = 480)
        assertEquals(500 - GAP - EDGE - STATUS_BAR, position.room)

        val top = placeAt(fieldTop = 500, height = position.room)
        assertEquals(STATUS_BAR + EDGE, top)
        assertTrue(top + position.room <= 500 - GAP, "The list covers its field")
    }

    @Test
    fun aListThatReachesUnderTheStatusBarDoesNotOpenAbove() {
        assertEquals(500 + FIELD + GAP, placeAt(fieldTop = 500, height = 480))
    }

    @Test
    fun aListOpensBelowWhileThereIsRoom() {
        assertEquals(100 + FIELD + GAP, placeAt(fieldTop = 100, height = 240))
    }

    /** The top of a list [height] tall, for a field at [fieldTop] in a window the keyboard has shortened. */
    private fun placeAt(
        fieldTop: Int,
        height: Int,
    ): Int {
        val field = IntRect(0, fieldTop, 400, fieldTop + FIELD)
        return position.calculatePosition(field, IntSize(400, 560), LayoutDirection.Ltr, IntSize(384, height)).y
    }

    private companion object {
        const val GAP = 2
        const val EDGE = 8
        const val STATUS_BAR = 60
        const val FIELD = 48
    }
}
