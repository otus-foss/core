package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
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
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens

/**
 * A two-line [EntryRow]: [CompactRowText.first] and the date, then [CompactRowText.second] and the
 * one thing that ends it, and an optional preview. Accessibility services read
 * [CompactRowText.description] instead of the visible text, because the marks are icons.
 *
 * A [read] row steps back through weight and color, never opacity, so its avatar stays as bright as
 * an unread one. While selected it keeps its weight but takes the unread colors, so the text reads on
 * the selected fill. Give [leading] an avatar of `EntryTokens.avatarSize`. Screen readers name what
 * holding the row does by [onLongClickLabel].
 */
@Composable
public fun CompactContentRow(
    text: CompactRowText,
    read: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selection: RowSelection? = null,
    size: EntrySize = EntrySize.Compact,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    leading: @Composable () -> Unit,
) {
    EntryRow(
        EntryTaps(onClick, onLongClick, onLongClickLabel),
        leading,
        modifier.semantics(mergeDescendants = true) {
            contentDescription = text.description
            stateDescription = text.stateLabel
        },
        selection = selection,
        size = size,
    ) {
        val selected = selection?.selected == true
        val tone = RowTone(read, quiet = read && !selected)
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

/** The first line, then the count pill right after it or before the date, then the date. */
@Composable
private fun FirstLine(
    text: CompactRowText,
    tone: RowTone,
) {
    CountedLine(
        line = { modifier ->
            RowLineText(text.first, tone.title, modifier) { EntryTitle(text.first.text, it, tone.title, tone.weight) }
        },
        text.countIn(CountPlacement.AfterFirst),
    ) {
        text.countIn(CountPlacement.BeforeTrailing)?.let { CountPill(it) }
        Text(text.trailing, color = tone.date, maxLines = 1, style = entryDetailStyle())
    }
}

/** The second line with the count pill after it, then what ends the row. */
@Composable
private fun SecondLine(
    text: CompactRowText,
    tone: RowTone,
) {
    CountedLine(
        line = { modifier ->
            RowLineText(text.second, tone.detail, modifier) { EntryDetail(text.second.text, it, tone.detail) }
        },
        text.countIn(CountPlacement.AfterSecond),
    ) {
        text.end?.let { RowEndSlot(it, tone.detail) }
    }
}

/** [line] with the [count] pill right after it, shrinking first, then [end], which never shrinks. */
@Composable
private fun CountedLine(
    line: @Composable (Modifier) -> Unit,
    count: String?,
    end: @Composable () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(InboxTokens.endGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(InboxTokens.markGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            line(Modifier.weight(1f, fill = false))
            if (count != null) CountPill(count)
        }
        end()
    }
}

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
