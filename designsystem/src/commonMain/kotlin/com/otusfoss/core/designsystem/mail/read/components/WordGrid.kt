package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** Where a word stands among the [MailWords], and the form of its label that fits there. */
internal data class WordCell(
    val x: Dp,
    val y: Dp,
    val width: Dp,
    val label: String,
)

/** The cells of the current words by key, in rows [rowHeight] tall, [height] in all. */
internal class WordGrid(
    val cells: Map<Any, WordCell>,
    val rowHeight: Dp,
    val height: Dp,
)

/**
 * Sets [words] in cells of equal width across [room], a row under the other. One, two, or three share a
 * row, and four stand two by two, unless the card is wide. Where a word's shortest label does not fit,
 * as with large text, fewer stand in each row. A row with fewer words than the others gives each more.
 */
@Composable
internal fun rememberWordGrid(
    words: List<MailWord>,
    room: Dp,
): WordGrid {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val styles = words.map { wordStyle(it) }
    val labels =
        words.zip(styles) { word, style ->
            (listOf(word.label) + word.shorter).map { label ->
                val text = measurer.measure(label, style, softWrap = false).size.width
                label to with(density) { text.toDp() }
            }
        }
    val needs =
        words.zip(labels) { word, forms ->
            val least = forms.last().second
            val yielded = with(density) { ReadTokens.wordYieldWidth.toDp() }
            word.frame + if (word.yields) min(least, yielded) else least
        }
    val most =
        when {
            words.size <= MOST_IN_A_ROW -> words.size
            room >= ReadTokens.wordWideRow -> MOST_ON_WIDE
            else -> 2
        }
    val columns = (most downTo 2).firstOrNull { count -> needs.all { it <= room / count } } ?: 1
    val rowHeight =
        with(density) { max(ReadTokens.lineHeight, ReadTokens.lineTextLineHeight.toDp() + Spacing.l * 2) }
    val cells =
        words
            .indices
            .chunked(columns)
            .flatMapIndexed { row, indices ->
                val width = room / indices.size
                indices.mapIndexed { column, index ->
                    val word = words[index]
                    val forms = labels[index]
                    val label = forms.firstOrNull { word.frame + it.second <= width }?.first ?: forms.last().first
                    word.key to WordCell(width * column, rowHeight * row, width, label)
                }
            }.toMap()
    val rows = (words.size + columns - 1) / columns.coerceAtLeast(1)
    return WordGrid(cells, rowHeight, if (words.isEmpty()) 0.dp else rowHeight * rows)
}

/** What a word takes besides its label. */
private val MailWord.frame: Dp
    get() {
        val icon = wordInset + ReadTokens.wordIconSize + ReadTokens.wordIconGap + wordInset
        return if (end == null) icon else icon + ReadTokens.wordIconGap + ReadTokens.wordActionWidth
    }

/** Each cell's inset at its sides. */
internal val wordInset = ReadTokens.wordGap / 2

private const val MOST_IN_A_ROW = 3
private const val MOST_ON_WIDE = 4
