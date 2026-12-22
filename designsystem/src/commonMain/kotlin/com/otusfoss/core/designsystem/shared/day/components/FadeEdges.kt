package com.otusfoss.core.designsystem.shared.day.components

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import kotlin.math.min

/** Fades the rows within [height] of an edge while there is more of the day past it. */
internal fun Modifier.fadeEdges(
    scroll: ScrollState,
    height: Dp = Sizes.edgeFade,
): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fade = height.toPx()
        val top = min(scroll.value / fade, 1f)
        val bottom = min((scroll.maxValue - scroll.value) / fade, 1f)
        drawRect(
            Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 1f - top),
                fade / size.height to Color.Black,
                1f - fade / size.height to Color.Black,
                1f to Color.Black.copy(alpha = 1f - bottom),
            ),
            blendMode = BlendMode.DstIn,
        )
    }
