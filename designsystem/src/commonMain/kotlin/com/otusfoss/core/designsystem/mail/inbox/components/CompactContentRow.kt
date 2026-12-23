package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.LocalTextStyle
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.controls.elements.CountPill
import com.otusfoss.core.designsystem.shared.rows.components.EntryCard
import com.otusfoss.core.designsystem.shared.rows.components.EntryNeighbors
import com.otusfoss.core.designsystem.shared.rows.components.EntrySize
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens

/**
 * A two-line [EntryCard]: [CompactRowText.first] and the date, then [CompactRowText.second] with
 * its marks and folders, and an optional preview. A [CompactRowText.quickUse] takes the folders'
 * place, see [QuickUseLine]. Accessibility services read
 * [CompactRowText.description] instead of the visible text, because the marks and pills are icons.
 *
 * A [read] row steps back through weight and color, its text, icons, and count all in text3, never
 * opacity, so its avatar stays as bright as an unread one. The exception is a date that leads, see
 * [CompactRowText.trailingLeads], which stays in text1 and takes a line of its own where it would
 * leave the first line too little, see [LeadingDateLine]. While selected the row keeps its weight but
 * takes the unread colors, so the text reads on the accent fill. Give [leading] an avatar of [size]'s
 * [EntrySize.avatarSize]. [neighbors] rounds the card less where other rows touch it. Screen
 * readers name what holding the row does by [onLongClickLabel].
 */
@Composable
public fun CompactContentRow(
    text: CompactRowText,
    read: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selection: RowSelection? = null,
    neighbors: EntryNeighbors = EntryNeighbors(),
    size: EntrySize = EntrySize.Compact,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    leading: @Composable () -> Unit,
) {
    EntryCard(
        EntryTaps(onClick, onLongClick, onLongClickLabel),
        leading,
        modifier.semantics(mergeDescendants = true) {
            contentDescription = text.description
            stateDescription = text.stateLabel
        },
        selection = selection,
        neighbors = neighbors,
        size = size,
    ) {
        val tone = RowTone(read, quiet = read && selection?.selected != true)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(InboxTokens.lineGap)) {
            FirstLine(text, tone)
            SecondLine(text, tone)
            if (text.previewLines > 0 && text.preview.isNotEmpty()) {
                Text(
                    text.preview,
                    color = OtusColors.text3,
                    fontSize = InboxTokens.compactLineSize,
                    lineHeight = InboxTokens.compactLineHeight,
                    maxLines = text.previewLines,
                    overflow = TextOverflow.Ellipsis,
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
    val count = text.countIn(CountPlacement.AfterFirst)
    if (text.trailingLeads) {
        LeadingDateLine(
            line = { LineAndCount(text.first, tone.first, tone, count) },
            date = { MarkedRow { TrailingEnd(text, tone) } },
        )
    } else {
        CountedLine(text.first, tone.first, tone, count) { TrailingEnd(text, tone) }
    }
}

/** The count pill that stands before the date, then the date. */
@Composable
private fun TrailingEnd(
    text: CompactRowText,
    tone: RowTone,
) {
    val count = text.countIn(CountPlacement.BeforeTrailing)
    if (count != null) CountPill(count, color = tone.detail)
    // A date that starts with its day, such as "29 Jan", would turn around in a right-to-left layout.
    val dateStyle = LocalTextStyle.current.copy(textDirection = TextDirection.ContentOrLtr)
    Text(
        text.trailing,
        color = if (text.trailingLeads) OtusColors.text1 else tone.detail,
        fontSize = InboxTokens.compactDateSize,
        lineHeight = InboxTokens.compactLineHeight,
        // A leading date on its own line may still be wider than it, and then wraps, with each line at the row's end.
        textAlign = if (text.trailingLeads) rowEnd() else null,
        maxLines = if (text.trailingLeads) Int.MAX_VALUE else 1,
        style = dateStyle.copy(lineBreak = LineBreak.Heading),
    )
}

/** The side a row ends on. [TextAlign.End] would follow the date's own direction instead of the row's. */
@Composable
private fun rowEnd(): TextAlign =
    if (LocalLayoutDirection.current == LayoutDirection.Ltr) TextAlign.Right else TextAlign.Left

/** The second line with the count pill after it, then the marks and either the folders and "+N" or a quick use. */
@Composable
private fun SecondLine(
    text: CompactRowText,
    tone: RowTone,
) {
    val count = text.countIn(CountPlacement.AfterSecond)
    val quickUse = text.quickUse
    if (quickUse == null) {
        CountedLine(text.second, tone.second, tone, count) { RowEndIcons(text, tone.detail) }
    } else {
        QuickUseLine(text, quickUse, count, tone.second, tone.detail)
    }
}

/** [line] with the [count] pill right after it, shrinking first, then [end], which never shrinks. */
@Composable
private fun CountedLine(
    line: RowLine,
    style: LineStyle,
    tone: RowTone,
    count: String?,
    end: @Composable () -> Unit,
) {
    MarkedRow {
        LineAndCount(line, style, tone, count, Modifier.weight(1f))
        end()
    }
}

@Composable
private fun LineAndCount(
    line: RowLine,
    style: LineStyle,
    tone: RowTone,
    count: String?,
    modifier: Modifier = Modifier,
) {
    MarkedRow(modifier) {
        RowLineText(line, style, tone.detail, Modifier.weight(1f, fill = false))
        if (count != null) CountPill(count, color = tone.detail)
    }
}

/** The parts of a line, side by side and centered on each other. */
@Composable
private fun MarkedRow(
    modifier: Modifier = Modifier,
    parts: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(InboxTokens.markGap),
        verticalAlignment = Alignment.CenterVertically,
        content = parts,
    )
}

private fun CompactRowText.countIn(placement: CountPlacement): String? = count?.takeIf { countPlacement == placement }

/**
 * How a row's text and small parts draw. A [quiet] row, one read and not selected, draws in text3
 * throughout; [detail] is the color of the date, the count pill, and the plain icons and marks.
 */
private class RowTone(
    read: Boolean,
    quiet: Boolean,
) {
    val first: LineStyle =
        LineStyle(
            if (quiet) OtusColors.text3 else OtusColors.text1,
            InboxTokens.compactTitleSize,
            InboxTokens.compactTitleLineHeight,
            if (read) FontWeight.Normal else FontWeight.SemiBold,
        )
    val second: LineStyle =
        LineStyle(
            if (quiet) OtusColors.text3 else OtusColors.text2,
            InboxTokens.compactLineSize,
            InboxTokens.compactLineHeight,
        )
    val detail: Color = if (quiet) OtusColors.text3 else OtusColors.text2
}
