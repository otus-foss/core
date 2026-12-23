package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens

/**
 * Fades the right edge of a label that does not fit, in place of an ellipsis, when [clipped]. A
 * line that does not wrap is laid out from the left and cut on the right, whatever its direction.
 */
internal fun Modifier.fadeRight(clipped: Boolean): Modifier = fadeEdge(clipped, atRight = true)

/**
 * Fades the end of a label made of several texts while together they are wider than their room:
 * the right edge of a label that reads left to right in [direction], else the left one.
 */
@Composable
internal fun Modifier.fadeEndWhenCut(direction: LayoutDirection): Modifier {
    var clipped by remember { mutableStateOf(false) }
    return fadeEdge(clipped, atRight = direction == LayoutDirection.Ltr).layout { label, constraints ->
        clipped = label.maxIntrinsicWidth(constraints.maxHeight) > constraints.maxWidth
        val placed = label.measure(constraints)
        layout(placed.width, placed.height) { placed.place(0, 0) }
    }
}

private fun Modifier.fadeEdge(
    clipped: Boolean,
    atRight: Boolean,
): Modifier =
    if (!clipped) {
        this
    } else {
        graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
            drawContent()
            val fade = ControlTokens.labelFade.toPx().coerceAtMost(size.width)
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color.Black, Color.Transparent),
                    startX = if (atRight) size.width - fade else fade,
                    endX = if (atRight) size.width else 0f,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
    }
