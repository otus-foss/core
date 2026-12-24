package com.otusfoss.core.designsystem.theme.shapes

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/** A side of a surface that lies over the page. The others meet the screen's edge or another surface. */
internal enum class SurfaceSide { Start, Top, End, Bottom }

/**
 * Outlines a `bgDark` surface along [sides] in a theme where it looks like the page. In other themes
 * the line would have the surface's own color and only harden its soft corners, so there is none.
 */
internal fun Modifier.surfaceEdge(
    shape: Shape,
    sides: Set<SurfaceSide>,
): Modifier = if (OtusColors.surfaceEdge == OtusColors.bgDark) this else openEdge(shape, OtusColors.surfaceEdge, sides)

/**
 * A hairline in [color] around [shape] along [sides], over the content. It runs past the other
 * sides, so nothing shows there.
 */
internal fun Modifier.openEdge(
    shape: Shape,
    color: Color,
    sides: Set<SurfaceSide>,
): Modifier =
    drawWithCache {
        val width = Sizes.borderWidth.toPx()

        fun inset(side: SurfaceSide) = if (side in sides) width / 2 else -width
        val ltr = layoutDirection == LayoutDirection.Ltr
        val left = inset(if (ltr) SurfaceSide.Start else SurfaceSide.End)
        val right = size.width - inset(if (ltr) SurfaceSide.End else SurfaceSide.Start)
        val bottom = size.height - inset(SurfaceSide.Bottom)
        val outline = shape.toPath(Rect(left, inset(SurfaceSide.Top), right, bottom), layoutDirection, this)
        onDrawWithContent {
            drawContent()
            clipRect { drawPath(outline, color, style = Stroke(width)) }
        }
    }
