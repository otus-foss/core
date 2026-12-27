package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import kotlin.math.roundToInt

/**
 * The whole-day blocks above the hours of [columns] days. It opens and closes as they come and go,
 * and scrolls once more rows than [WHOLE_DAY_ROWS][TimeGridTokens.WHOLE_DAY_ROWS] stack up. [card]
 * draws a block, given its height and its place in the reading order.
 */
@Composable
internal fun WholeDayRow(
    spans: List<WholeDaySpan>,
    columns: Int,
    gutter: Dp,
    card: @Composable (GridBlock, height: Dp, readAt: Int) -> Unit,
) {
    val scale = LocalMotionScale.current
    AnimatedContent(
        spans,
        Modifier.fillMaxWidth(),
        transitionSpec = {
            (fadeIn(Motion.tween(scale = scale)) togetherWith fadeOut(Motion.tween(scale = scale))).using(
                SizeTransform { _, _ -> Motion.tween(scale = scale) },
            )
        },
        label = "Whole-day row",
        // Only the row appearing or going moves the grid; new blocks just take their place in it.
        contentKey = { it.isEmpty() },
    ) { shown ->
        if (shown.isEmpty()) Spacer(Modifier.fillMaxWidth()) else WholeDays(shown, columns, gutter, card)
    }
}

@Composable
private fun WholeDays(
    spans: List<WholeDaySpan>,
    columns: Int,
    gutter: Dp,
    card: @Composable (GridBlock, height: Dp, readAt: Int) -> Unit,
) {
    val row = wholeDayRowHeight()
    val most = row * TimeGridTokens.WHOLE_DAY_ROWS + TimeGridTokens.wholeDayGap * TimeGridTokens.WHOLE_DAY_ROWS
    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                top = TimeGridTokens.wholeDayTop,
                bottom = TimeGridTokens.wholeDayBottom,
                end = TimeGridTokens.end,
            ),
    ) {
        Box(Modifier.width(gutter).height(row), contentAlignment = Alignment.CenterStart) {
            FadingText(
                "All day",
                Modifier.padding(start = TimeGridTokens.labelStart),
                OtusColors.text2,
                TypeScale.detail,
                maxLines = 2,
                wholeWords = true,
            )
        }
        val scroll = rememberScrollState()
        Box(
            Modifier
                .weight(1f)
                .heightIn(max = most)
                .fadeEdges(scroll, Spacing.l)
                .verticalScroll(scroll),
        ) {
            SpanLayout(
                spans,
                columns,
                row,
                Modifier.fillMaxWidth().loneDayInset(columns).animateContentSize(motionTween()),
            ) { span, at ->
                card(span.block, row, at)
            }
        }
    }
}

/** At least tall enough for a title at the user's text size. */
@Composable
private fun wholeDayRowHeight(): Dp =
    with(LocalDensity.current) { DayTokens.blockTextTop + DayTokens.blockTitleLine.toDp() }
        .coerceAtLeast(TimeGridTokens.wholeDayHeight)

/** The least a [WholeDayRow] with blocks takes: one of them and the room around it. */
@Composable
internal fun wholeDayLeast(): Dp = TimeGridTokens.wholeDayTop + wholeDayRowHeight() + TimeGridTokens.wholeDayBottom

/** A card in each of [spans], drawn by [card], across its columns and in its row. */
@Composable
private fun SpanLayout(
    spans: List<WholeDaySpan>,
    columns: Int,
    row: Dp,
    modifier: Modifier,
    card: @Composable (WholeDaySpan, index: Int) -> Unit,
) {
    Layout(
        content = { spans.forEachIndexed { index, span -> key(span.block.id) { card(span, index) } } },
        modifier = modifier,
    ) { measurables, constraints ->
        val column = constraints.maxWidth.toFloat() / columns
        val side = TimeGridTokens.blockSide.roundToPx()
        val step = row.roundToPx() + TimeGridTokens.wholeDayGap.roundToPx()
        val cards =
            measurables.zip(spans) { measurable, span ->
                val from = (column * span.first).roundToInt() + side
                val to = (column * (span.last + 1)).roundToInt() - side
                measurable.measure(Constraints.fixedWidth((to - from).coerceAtLeast(0))) to
                    IntOffset(from, step * span.row)
            }
        val rows = spans.maxOf { it.row } + 1
        layout(constraints.maxWidth, step * rows - TimeGridTokens.wholeDayGap.roundToPx()) {
            cards.forEach { (card, at) -> card.placeRelative(at) }
        }
    }
}
