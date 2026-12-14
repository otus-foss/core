package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
