package com.otusfoss.core.designsystem.theme.shapes

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/** The end of a surface that lies free, while its opposite end meets the screen's edge or another surface. */
internal enum class FreeEnd { Top, Bottom }

/**
 * A hairline in [color] around the [free] end of [shape], and its sides too with [sides], over the
 * content. It runs past the other end and, without [sides], past the sides, so nothing shows there.
 */
internal fun Modifier.openEdge(
    shape: Shape,
    color: Color,
    free: FreeEnd,
    sides: Boolean,
): Modifier =
    drawWithCache {
        val width = Sizes.borderWidth.toPx()
        val side = if (sides) width / 2 else -width
        val top = if (free == FreeEnd.Top) width / 2 else -width
        val bottom = if (free == FreeEnd.Bottom) width / 2 else -width
        val outline =
            shape.toPath(Rect(side, top, size.width - side, size.height - bottom), layoutDirection, this)
        onDrawWithContent {
            drawContent()
            clipRect { drawPath(outline, color, style = Stroke(width)) }
        }
    }
