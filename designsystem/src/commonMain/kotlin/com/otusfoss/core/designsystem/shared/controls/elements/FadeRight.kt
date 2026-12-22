package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens

/**
 * Fades the right edge of a label that does not fit, in place of an ellipsis, when [clipped]. A
 * line that does not wrap is laid out from the left and cut on the right, whatever its direction.
 */
internal fun Modifier.fadeRight(clipped: Boolean): Modifier =
    if (!clipped) {
        this
    } else {
        graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
            drawContent()
            fadeEdge(opaque = size.width - fadeWidth(), clear = size.width)
        }
    }

/**
 * For a line [width] pixels wide that does not fit and starts at its right end, such as a Hebrew
 * one: draws it moved left until that end shows, and fades the left edge, where it is now cut.
 */
internal fun Modifier.fadeLeft(width: Float): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        clipRect { translate(left = size.width - width) { this@drawWithContent.drawContent() } }
        fadeEdge(opaque = fadeWidth(), clear = 0f)
    }

private fun ContentDrawScope.fadeWidth(): Float = ControlTokens.labelFade.toPx().coerceAtMost(size.width)

/** Fades what is drawn so far from [opaque] to nothing at [clear], both x positions. */
private fun ContentDrawScope.fadeEdge(
    opaque: Float,
    clear: Float,
) = drawRect(
    Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = opaque, endX = clear),
    blendMode = BlendMode.DstIn,
)
