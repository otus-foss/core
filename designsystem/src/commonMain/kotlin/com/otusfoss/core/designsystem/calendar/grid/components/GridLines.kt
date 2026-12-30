package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The line of every hour from [gutter] on, with its time before it. They are drawn rather than
 * composed, so a pager can hold three grids. Screen readers skip them: each block says its time.
 */
@Composable
internal fun Modifier.hourLines(gutter: Dp): Modifier {
    val measurer = rememberTextMeasurer()
    val style =
        panelTextStyle().copy(
            fontSize = TypeScale.detail,
            lineHeight = TextUnit.Unspecified,
            color = OtusColors.text3,
        )
    val line = OtusColors.strokeBgDark
    return drawWithCache {
        val labels = List(HOURS) { measurer.measure(clock(it * MINUTES_PER_HOUR), style) }
        val rtl = layoutDirection == LayoutDirection.Rtl
        val stroke = Sizes.borderWidth.toPx()
        val lineFrom = (if (rtl) TimeGridTokens.end else gutter).toPx()
        val lineTo = size.width - (if (rtl) gutter else TimeGridTokens.end).toPx()
        onDrawBehind {
            // Midnight's line, every hour's, and the one that closes the day.
            repeat(HOURS + 1) { hour ->
                val y = (TimeGridTokens.edge + minutesHigh(hour * MINUTES_PER_HOUR)).toPx()
                drawRect(line, Offset(lineFrom, y), Size(lineTo - lineFrom, stroke))
                val label = labels.getOrNull(hour) ?: return@repeat
                val start = TimeGridTokens.labelStart.toPx()
                val x = if (rtl) size.width - start - label.size.width else start
                drawText(label, topLeft = Offset(x, y + (stroke - label.size.height) / 2))
            }
        }
    }
}

/** A line between each two of [columns] equal columns. */
@Composable
internal fun Modifier.columnLines(columns: Int): Modifier {
    val line = OtusColors.strokeBgDark
    return drawBehind {
        val stroke = Sizes.borderWidth.toPx()
        for (column in 1 until columns) {
            drawRect(line, Offset(size.width * column / columns, 0f), Size(stroke, size.height))
        }
    }
}

private const val HOURS = 24
