package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * Fades the content out over [Sizes.edgeFade] at its bottom, as the pill rail fades its pills
 * before its edge. Behind the last [height], such as where a footer floats, nothing shows.
 */
internal fun Modifier.fadeBottom(height: Dp = 0.dp): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val end = size.height - height.toPx()
            val start = end - Sizes.edgeFade.toPx()
            // The gradient clamps to transparent below its end, so the footer's band stays clear.
            drawRect(
                Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = start, endY = end),
                topLeft = Offset(0f, start),
                blendMode = BlendMode.DstIn,
            )
        }
