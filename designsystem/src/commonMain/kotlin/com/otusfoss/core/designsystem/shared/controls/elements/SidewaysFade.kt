package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Fades a side, [width] wide, only while [scroll] has more past it, in either text direction. It
 * eases in while the first few dp go out of sight, then stays full: that little already cuts a
 * letter. [clear] is a stretch from the left edge that stays unfaded, such as a text field's cursor: a fade
 * that would cover it starts past it.
 */
internal fun Modifier.sidewaysFade(
    scroll: ScrollState,
    width: Dp,
    clear: () -> ClosedFloatingPointRange<Float>? = { null },
): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fade = width.toPx().coerceAtMost(size.width / 2)
        val kept = clear()
        val left = kept?.start?.coerceAtMost(fade) ?: fade
        val right = kept?.let { (size.width - it.endInclusive).coerceAtMost(fade) } ?: fade
        val rtl = layoutDirection == LayoutDirection.Rtl
        val full = FULL_AFTER.toPx()
        val start = (scroll.value / full).coerceIn(0f, 1f)
        val end = ((scroll.maxValue - scroll.value) / full).coerceIn(0f, 1f)
        drawEdgeFade(if (rtl) end else start, left, atEnd = false)
        drawEdgeFade(if (rtl) start else end, right, atEnd = true)
    }

/** How much is hidden past a side once its fade is at full strength. */
private val FULL_AFTER = 4.dp

/** Fades what is drawn so far toward the left or, [atEnd], the right, over [fade] pixels. */
internal fun DrawScope.drawEdgeFade(
    strength: Float,
    fade: Float,
    atEnd: Boolean,
) {
    if (strength == 0f || fade <= 0f) return
    val edge = Color.Black.copy(alpha = 1f - strength)
    drawRect(
        Brush.horizontalGradient(
            if (atEnd) listOf(Color.Black, edge) else listOf(edge, Color.Black),
            startX = if (atEnd) size.width - fade else 0f,
            endX = if (atEnd) size.width else fade,
        ),
        topLeft = Offset(if (atEnd) size.width - fade else 0f, 0f),
        size = Size(fade, size.height),
        blendMode = BlendMode.DstIn,
    )
}
