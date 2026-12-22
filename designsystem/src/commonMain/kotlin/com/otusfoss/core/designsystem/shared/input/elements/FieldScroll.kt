package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * How a single-line text field shows [text] that does not fit it: the field's own [scroll], and
 * where its cursor stands in what is shown. The field reports [focused], [width] and [layout].
 */
@Stable
internal class FieldScroll(
    private val text: TextFieldState,
    val scroll: ScrollState,
) {
    var focused by mutableStateOf(false)
    var width by mutableIntStateOf(0)
    var layout: () -> TextLayoutResult? by mutableStateOf({ null })
    var rightToLeft by mutableStateOf(false)

    /** The cursor in the text's own coordinates; null while the field shows none. */
    private fun cursorInText(): Rect? {
        val result = layout().takeIf { focused } ?: return null
        return result.getCursorRect(text.selection.end.coerceIn(0, result.layoutInput.text.length))
    }

    /** How far the text is moved from where its left edge meets the field's. */
    private val shift: Int get() = if (rightToLeft) scroll.value - scroll.maxValue else -scroll.value

    /** The stretch of the field the cursor, [thickness] wide, covers; null while none is in view. */
    fun cursor(thickness: Float): ClosedFloatingPointRange<Float>? {
        val left = cursorInText()?.let { it.left + shift } ?: return null
        return (left..left + thickness).takeIf { left >= 0f && left <= width }
    }

    /**
     * Scrolls so that the cursor, [thickness] wide, stands [margin] inside a side with more text
     * past it, each time the cursor, the text, or the field changes. Runs until cancelled.
     */
    suspend fun keepCursorInside(
        margin: Float,
        thickness: Float,
    ) {
        snapshotFlow { Triple(cursorInText(), width, scroll.maxValue) }.collect { (cursor, width, _) ->
            if (cursor == null) return@collect
            val left = cursor.left + shift
            val inside = margin.coerceAtMost((width - thickness) / 2).coerceAtLeast(0f)
            val move = left.coerceIn(inside, (width - thickness - inside).coerceAtLeast(inside)) - left
            if (move != 0f) scroll.scrollBy(if (rightToLeft) move else -move)
        }
    }
}

/** A [FieldScroll] for [text] whose cursor keeps [margin] from a side that hides text. */
@Composable
internal fun rememberFieldScroll(
    text: TextFieldState,
    scroll: ScrollState,
    margin: Dp,
): FieldScroll {
    val field = remember(text, scroll) { FieldScroll(text, scroll) }
    field.rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    LaunchedEffect(field, density, margin) {
        with(density) { field.keepCursorInside(margin.toPx(), CURSOR_THICKNESS.toPx()) }
    }
    return field
}

/** How wide a text field draws its cursor. */
internal val CURSOR_THICKNESS = 2.dp
