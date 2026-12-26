package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.SwipeTokens
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The row itself, [inset] from the edges and moved by [offset]. It is opaque, so the revealed area never
 * shows through it, and its corners round on that side as it moves off the edge.
 */
@Composable
internal fun SwipeForeground(
    offset: Float,
    inset: PaddingValues,
    content: @Composable () -> Unit,
) {
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val radius = with(LocalDensity.current) { abs(offset).toDp() }.coerceAtMost(SwipeTokens.rowRadius)
    val start = if (offset > 0f) radius else 0.dp
    val end = if (offset < 0f) radius else 0.dp
    Box(
        Modifier
            .fillMaxWidth()
            .offset { IntOffset((offset * sign).roundToInt(), 0) }
            .background(OtusColors.bgRegular, RoundedCornerShape(start, end, end, start))
            .padding(inset),
    ) { content() }
}
