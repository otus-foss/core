package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.toPath
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

internal fun Modifier.panelSurface(geometry: PanelLayoutState): Modifier =
    drawWithCache {
        val edge = PanelEdge(border = Sizes.borderWidth.toPx(), tip = PanelTokens.tipRadius.toPx())
        onDrawBehind {
            val frame = geometry.frame(PanelTokens.pillRing.toPx(), edge.border) ?: return@onDrawBehind
            drawPanelFrame(frame, edge)
        }
    }

/**
 * The pens that draw the panel, in pixels. Its shape is drawn [tip] smaller and filled out again
 * with a round pen, which rounds the points where a cutout meets the edge and leaves the rest as it is.
 */
private class PanelEdge(
    val border: Float,
    val tip: Float,
) {
    val outline = Stroke(tip * 2, join = StrokeJoin.Round)
    val surface = Stroke((tip - border) * 2, join = StrokeJoin.Round)
}

private fun DrawScope.drawPanelFrame(
    frame: PanelFrame,
    edge: PanelEdge,
) {
    // Rail holes reach into the trailing action's hole, so they merge with it like neighboring pills
    // do and the pills' fade is the only edge, never a cut where the rail stops.
    val railEnd =
        frame.holes
            .filterNot { it.scrolling }
            .minOfOrNull { it.bounds.center.x }
            ?.coerceAtLeast(frame.viewport.right)
            ?: frame.viewport.right
    val rail = Rect(frame.viewport.left, 0f, railEnd, size.height).inflate(edge.tip)
    val viewport = Path().apply { addRect(rail) }
    // Holes are opaque geometry on their pills. Blending them by opacity would show two half-visible
    // contours while pill groups swap.
    val surface =
        frame.holes.fold(panelShape(frame.bottom, edge)) { shape, hole ->
            val rect = hole.bounds.inflate(edge.tip)
            val cutout = Path().apply { addRoundRect(RoundRect(rect, CornerRadius(rect.height / 2))) }
            val clipped = if (hole.scrolling) Path.combine(PathOperation.Intersect, cutout, viewport) else cutout
            Path.combine(PathOperation.Difference, shape, clipped)
        }
    // The panel's top and sides run past the screen edges, so only the bottom edge and the holes show an outline.
    clipRect(0f, 0f, size.width, size.height) {
        drawPath(surface, OtusColors.surfaceEdge, style = edge.outline)
        drawPath(surface, OtusColors.bgDark, style = edge.surface)
        drawPath(surface, OtusColors.bgDark)
    }
}

/**
 * The panel down to its [bottom], drawn the [edge]'s tip smaller all around. It is square at the top
 * and sides, which end up just past the screen edges, and its lower corners round smoothly.
 */
private fun DrawScope.panelShape(
    bottom: Float,
    edge: PanelEdge,
): Path {
    val inset = edge.tip - edge.border
    val corner = CornerSize(PanelTokens.bottomRadius.toPx() - edge.tip)
    val shape = SmoothCornerShape(CornerSize(0f), CornerSize(0f), corner, corner)
    return shape.toPath(Rect(inset, 0f, size.width - inset, bottom - edge.tip), layoutDirection, this)
}
