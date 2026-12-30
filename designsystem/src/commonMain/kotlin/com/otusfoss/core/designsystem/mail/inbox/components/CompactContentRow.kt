package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.controls.elements.CountPill
import com.otusfoss.core.designsystem.shared.rows.components.EntryDetail
import com.otusfoss.core.designsystem.shared.rows.components.EntryLines
import com.otusfoss.core.designsystem.shared.rows.components.EntryRow
import com.otusfoss.core.designsystem.shared.rows.components.EntrySize
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.EntryTitle
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.shared.rows.components.entryDetailStyle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens

/**
 * A two-line [EntryRow]: [CompactRowText.first] and the date, then [CompactRowText.second] and the
 * one thing that ends it, and an optional preview. Accessibility services read
 * [CompactRowText.description] instead of the visible text, because the marks are icons.
 *
 * A [read] row steps back through weight and color, never opacity, so its avatar stays as bright as
 * an unread one. Only a date that leads, see [CompactRowText.trailingLeads], stays in text1. While
 * selected it keeps its weight but takes the unread colors, so the text reads on the selected fill.
 * Give [leading] an avatar of `EntryTokens.avatarSize`. [taps] says what a tap and a hold do, on the
 * row and on its avatar.
 */
@Composable
public fun CompactContentRow(
    text: CompactRowText,
    read: Boolean,
    taps: EntryTaps,
    modifier: Modifier = Modifier,
    selection: RowSelection? = null,
    size: EntrySize = EntrySize.Compact,
    leading: @Composable () -> Unit,
) {
    val selected = selection?.selected == true
    val tone = RowTone(read, quiet = read && !selected)
    EntryRow(
        taps,
        leading,
        modifier.semantics(mergeDescendants = true) {
            contentDescription = text.description
            stateDescription = text.stateLabel
        },
        selection = selection,
        size = size,
        decorate = { content -> MailStack(text.countIn(CountPlacement.Stack), tone.title, tone.weight, content) },
    ) {
        EntryLines(Modifier.weight(1f)) {
            FirstLine(text, tone)
            SecondLine(text, tone)
            if (text.previewLines > 0 && text.preview.isNotEmpty()) {
                EntryDetail(
                    text.preview,
                    color = if (selected) OtusColors.text2 else OtusColors.text3,
                    maxLines = text.previewLines,
                )
            }
        }
    }
}

/**
 * The first line, then the count pill right after it or before the date, then the date. A date that
 * leads takes a line of its own where it would leave the first line too little.
 */
@Composable
private fun FirstLine(
    text: CompactRowText,
    tone: RowTone,
) {
    CountedLine(
        line = { modifier ->
            RowLineText(text.first, tone.title, EntryTokens.titleSize, modifier) {
                EntryTitle(text.first.text, it, tone.title, tone.weight)
            }
        },
        text.countIn(CountPlacement.AfterFirst),
        wraps = text.trailingLeads,
    ) {
        text.countIn(CountPlacement.BeforeTrailing)?.let { CountPill(it) }
        if (text.trailing.isNotEmpty()) {
            TrailingDate(text, if (text.trailingLeads) OtusColors.text1 else tone.date)
        }
    }
}

@Composable
private fun TrailingDate(
    text: CompactRowText,
    color: Color,
) = Text(
    text.trailing,
    color = color,
    // A leading date on its own line may still be wider than it, and then wraps, with each line at the row's end.
    textAlign = if (text.trailingLeads) rowEnd() else null,
    maxLines = if (text.trailingLeads) Int.MAX_VALUE else 1,
    // A date that starts with its day, such as "29 Jan", would turn around in a right-to-left layout.
    style = entryDetailStyle().copy(textDirection = TextDirection.ContentOrLtr, lineBreak = LineBreak.Heading),
)

/** The side a row ends on. [TextAlign.End] would follow the date's own direction instead of the row's. */
@Composable
private fun rowEnd(): TextAlign =
    if (LocalLayoutDirection.current == LayoutDirection.Ltr) TextAlign.Right else TextAlign.Left

/** The second line with the count pill after it, then what ends the row. */
@Composable
private fun SecondLine(
    text: CompactRowText,
    tone: RowTone,
) {
    CountedLine(
        line = { modifier ->
            RowLineText(text.second, tone.detail, EntryTokens.detailSize, modifier) {
                EntryDetail(text.second.text, it, tone.detail)
            }
        },
        text.countIn(CountPlacement.AfterSecond),
        wraps = text.end is RowEnd.QuickUse,
    ) {
        text.end?.let { RowEndSlot(it, tone.detail) }
    }
}

/**
 * [line] with the [count] pill right after it, shrinking first, then [end], which never shrinks. One
 * that [wraps] goes under the line where it would leave it too little, see [WrappingLine].
 */
@Composable
private fun CountedLine(
    line: @Composable (Modifier) -> Unit,
    count: String?,
    wraps: Boolean,
    end: @Composable () -> Unit,
) {
    val counted =
        @Composable { modifier: Modifier ->
            RowParts(InboxTokens.markGap, modifier) {
                line(Modifier.weight(1f, fill = false))
                if (count != null) CountPill(count)
            }
        }
    if (wraps) {
        WrappingLine(line = { counted(Modifier) }, end = { RowParts(InboxTokens.endGap) { end() } })
    } else {
        RowParts(InboxTokens.endGap) {
            counted(Modifier.weight(1f))
            end()
        }
    }
}

/** The parts of a line, side by side [gap] apart and centered on each other. */
@Composable
private fun RowParts(
    gap: Dp,
    modifier: Modifier = Modifier,
    parts: @Composable RowScope.() -> Unit,
) = Row(modifier, Arrangement.spacedBy(gap), Alignment.CenterVertically, content = parts)

private fun CompactRowText.countIn(placement: CountPlacement): String? = count?.takeIf { countPlacement == placement }

/** How a row's lines and date draw. A [quiet] row is one that is read and not selected. */
private class RowTone(
    read: Boolean,
    quiet: Boolean,
) {
    val title: Color = if (quiet) OtusColors.text2 else OtusColors.text1
    val weight: FontWeight = if (read) FontWeight.Normal else FontWeight.SemiBold
    val detail: Color = if (quiet) OtusColors.text3 else OtusColors.text2
    val date: Color = if (quiet) OtusColors.text3 else OtusColors.text1
}
