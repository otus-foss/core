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
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color.Black, Color.Transparent),
                    startX = size.width - ControlTokens.labelFade.toPx().coerceAtMost(size.width),
                    endX = size.width,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
    }

/** [fadeRight] for a label made of several texts, faded while together they are wider than their room. */
@Composable
internal fun Modifier.fadeRightWhenCut(): Modifier {
    var clipped by remember { mutableStateOf(false) }
    return fadeRight(clipped).layout { label, constraints ->
        clipped = label.maxIntrinsicWidth(constraints.maxHeight) > constraints.maxWidth
        val placed = label.measure(constraints)
        layout(placed.width, placed.height) { placed.place(0, 0) }
    }
}
