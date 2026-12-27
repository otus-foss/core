package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.controls.elements.drawEdgeFade
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/**
 * Pills in one row that scrolls sideways, fading at an edge with more pills past it, as the control
 * panel's rail does, with a [trailing] button that stays at the end, such as a filter button. The
 * first pill and the button's circle sit [inset] from the row's sides.
 */
@Composable
public fun PillRow(
    modifier: Modifier = Modifier,
    inset: Dp = PanelTokens.railInset,
    trailing: (@Composable () -> Unit)? = null,
    pills: @Composable RowScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    Row(
        modifier.fillMaxWidth().padding(end = inset - touchOverhang),
        horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f).scrollFade(scroll)) {
            Row(
                Modifier
                    .horizontalScroll(scroll, overscrollEffect = null)
                    .padding(start = inset),
                horizontalArrangement = Arrangement.spacedBy(PanelTokens.pillGap),
                verticalAlignment = Alignment.CenterVertically,
                content = pills,
            )
        }
        trailing?.invoke()
    }
}

/** How far a round button's touch target reaches past its circle. */
private val touchOverhang = (Sizes.touchTarget - Sizes.chipHeight) / 2

/** Fades the content at an edge [scroll] has more past, as the control panel's rail does. */
internal fun Modifier.scrollFade(scroll: ScrollState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val fade = Sizes.edgeFade.toPx().coerceAtMost(size.width / 2)
            val rtl = layoutDirection == LayoutDirection.Rtl
            val start = (scroll.value / fade).coerceIn(0f, 1f)
            val end = ((scroll.maxValue - scroll.value) / fade).coerceIn(0f, 1f)
            drawEdgeFade(if (rtl) end else start, fade, atEnd = false)
            drawEdgeFade(if (rtl) start else end, fade, atEnd = true)
        }
