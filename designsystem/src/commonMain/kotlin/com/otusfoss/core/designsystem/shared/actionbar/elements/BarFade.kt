package com.otusfoss.core.designsystem.shared.actionbar.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens

/**
 * Fades a page out into its own color behind its action bar, over the [height] at its bottom that an
 * [ActionBarHost][com.otusfoss.core.designsystem.shared.actionbar.components.ActionBarHost] tells it to
 * keep clear. The page is gone from the bar's top down, so no text shows between the bar's parts. A card
 * that stands on the bar, [lift] pixels tall with the gap under it, raises the fade to its own top.
 * Place it over the page's body and under its dim and control panel. It takes no touches.
 */
@Composable
public fun BoxScope.BarFade(
    height: Dp,
    lift: () -> Float = { 0f },
) {
    val page = OtusColors.bgRegular
    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .height(height)
            .drawBehind {
                // Counted from the bottom, since a page may leave less than [height] above it.
                val top = size.height - height.toPx() - lift()
                val faded = listOf(page.copy(alpha = 0f), page)
                drawRect(
                    Brush.verticalGradient(faded, top, top + ActionBarTokens.fadeAbove.toPx()),
                    Offset(0f, top),
                    Size(size.width, size.height - top),
                )
            },
    )
}
