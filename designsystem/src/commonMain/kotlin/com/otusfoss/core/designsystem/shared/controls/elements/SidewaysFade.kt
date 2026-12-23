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

/** Fades a side, [width] wide, only while [scroll] has more past it, in either text direction. */
internal fun Modifier.sidewaysFade(
    scroll: ScrollState,
    width: Dp,
): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fade = width.toPx().coerceAtMost(size.width / 2)
        val rtl = layoutDirection == LayoutDirection.Rtl
        drawEdgeFade((scroll.value / fade).coerceIn(0f, 1f), fade, atEnd = rtl)
        drawEdgeFade(((scroll.maxValue - scroll.value) / fade).coerceIn(0f, 1f), fade, atEnd = !rtl)
    }

/** Fades what is drawn so far toward the left or, [atEnd], the right, over [fade] pixels. */
internal fun DrawScope.drawEdgeFade(
    strength: Float,
    fade: Float,
    atEnd: Boolean,
) {
    if (strength == 0f) return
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
