package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.offset
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/**
 * A dot of [color] before the name in [content], such as a calendar's color before its name. The
 * dot stands by the name's first line, also when the name wraps, and goes with it where there is no room.
 */
@Composable
internal fun DotLabel(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        content = {
            Box(Modifier.size(Sizes.colorDot).background(color, CircleShape))
            content()
        },
        modifier = modifier,
    ) { (mark, name), constraints ->
        val dot = mark.measure(Constraints(maxHeight = constraints.maxHeight))
        val start = dot.width + StripTokens.glyphGap.roundToPx()
        val text = name.measure(constraints.copy(minWidth = 0, minHeight = 0).offset(horizontal = -start))
        // The last baseline sits as far below the first as the lines after the first are tall.
        val firstLine = text.height - (text[LastBaseline] - text[FirstBaseline])
        val label = maxOf(text.height, dot.height)
        val height = constraints.constrainHeight(label)
        val top = Alignment.CenterVertically.align(label, height)
        layout(start + text.width, height) {
            dot.placeRelative(0, top + Alignment.CenterVertically.align(dot.height, maxOf(firstLine, dot.height)))
            text.placeRelative(start, top + Alignment.CenterVertically.align(text.height, label))
        }
    }
}
