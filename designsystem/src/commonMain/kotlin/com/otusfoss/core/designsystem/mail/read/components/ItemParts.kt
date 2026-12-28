package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import kotlin.math.max
import kotlin.math.min

/**
 * An item's [symbol], its [words], and what stands at its [end], [endGap] after them. Where the words of
 * a [whole] item do not fit beside the end, it takes a row of its own under them. The words of an
 * [unfolded] item grow down from where they stood with each text on one row, and nothing else moves.
 */
@Composable
internal fun ItemParts(
    symbol: @Composable () -> Unit,
    words: @Composable () -> Unit,
    end: @Composable () -> Unit,
    endGap: Dp,
    whole: Boolean,
    unfolded: Boolean,
    modifier: Modifier = Modifier,
) {
    Layout(listOf(symbol, words, end), modifier) { (symbols, texts, ends), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val mark = symbols.single().measure(loose)
        val tail = ends.singleOrNull()?.measure(loose)
        val start = mark.width + ReadTokens.itemGap.roundToPx()
        val full = constraints.maxWidth - start
        val beside = if (tail == null) full else full - endGap.roundToPx() - tail.width
        val under = whole && tail != null && texts.single().maxIntrinsicWidth(Constraints.Infinity) > beside
        val room = (if (under) full else beside).coerceAtLeast(0)
        val text = texts.single().measure(Constraints.fixedWidth(room))
        val still = if (unfolded) min(texts.single().heightOnOneRow(), text.height) else text.height
        val folded = max(still + ReadTokens.itemTextMargin.roundToPx() * 2, ReadTokens.itemHeight.roundToPx())
        val row = folded + text.height - still
        layout(constraints.maxWidth, if (under) row + tail.height else row) {
            mark.placeRelative(0, Alignment.CenterVertically.align(mark.height, folded))
            text.placeRelative(start, Alignment.CenterVertically.align(still, folded))
            val top = if (under) row else Alignment.CenterVertically.align(tail?.height ?: 0, folded)
            tail?.placeRelative(constraints.maxWidth - tail.width, top)
        }
    }
}

/** The height of these words while nothing limits their width, so each text takes one row. */
private fun IntrinsicMeasurable.heightOnOneRow(): Int = minIntrinsicHeight(Constraints.Infinity)

@Composable
internal fun ItemTitle(
    title: String,
    color: Color,
    rows: Int,
) = FadingText(
    title,
    Modifier,
    color,
    ReadTokens.itemTitleSize,
    FontWeight.SemiBold,
    ReadTokens.itemTitleLineHeight,
    maxLines = rows,
)

/** One quiet line of a card, which fades out where it does not fit. */
@Composable
internal fun ItemText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
) = FadingText(
    text,
    modifier,
    OtusColors.text2,
    ReadTokens.lineTextSize,
    lineHeight = ReadTokens.lineTextLineHeight,
    maxLines = maxLines,
)
