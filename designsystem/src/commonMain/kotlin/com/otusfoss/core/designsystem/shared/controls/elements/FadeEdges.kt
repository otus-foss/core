package com.otusfoss.core.designsystem.shared.controls.elements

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

/**
 * Fades the top and bottom edges of content that scrolls by [scroll] over [height], each only while
 * there is more past it. Put it before `verticalScroll`, so the edges stay in place while the content moves.
 */
public fun Modifier.fadeEdges(
    scroll: ScrollState,
    height: Dp = Sizes.edgeFade,
): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        if (size.isEmpty()) return@drawWithContent
        val fade = min(height.toPx(), size.height / 2)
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
