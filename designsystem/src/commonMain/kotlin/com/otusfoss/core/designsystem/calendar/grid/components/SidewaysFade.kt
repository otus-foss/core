package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.panels.components.drawEdgeFade
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens

/** Fades a side while [scroll] has more columns past it, in either text direction. */
internal fun Modifier.sidewaysFade(scroll: ScrollState): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fade = TimeGridTokens.sideFade.toPx().coerceAtMost(size.width / 2)
        val rtl = layoutDirection == LayoutDirection.Rtl
        drawEdgeFade((scroll.value / fade).coerceIn(0f, 1f), fade, atEnd = rtl)
        drawEdgeFade(((scroll.maxValue - scroll.value) / fade).coerceIn(0f, 1f), fade, atEnd = !rtl)
    }
