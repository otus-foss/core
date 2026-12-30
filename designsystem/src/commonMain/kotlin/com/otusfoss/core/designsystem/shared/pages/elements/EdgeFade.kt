package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * Hides a page's text behind what floats over its top edge: the page's color fills [modifier]'s
 * height and fades out over the last [PageTokens.edgeFade] of it. It takes no touches.
 */
@Composable
public fun EdgeFade(modifier: Modifier = Modifier) {
    val page = OtusColors.bgRegular
    val clear = page.copy(alpha = 0f)
    Box(
        modifier.fillMaxWidth().drawBehind {
            val fade = PageTokens.edgeFade.toPx()
            drawRect(Brush.verticalGradient(listOf(page, clear), startY = size.height - fade, endY = size.height))
        },
    )
}
