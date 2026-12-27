package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.day.components.DayTimeline
import com.otusfoss.core.designsystem.shared.day.components.InviteDay
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.max
import kotlin.math.min

/**
 * An invite as a mail's [MailItem], with the answers in a row under it, or its one step as the item's
 * button. Tapping the item runs [onOpen], which grows it into an [InviteCard].
 */
@Composable
public fun InviteItem(
    content: InviteContent,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        InviteTitle(content, open = false, onOpen) { content.detail?.let { ItemText(it) } }
        InviteAnswerRow(content.footer)
    }
}

/**
 * An [InviteItem] grown over the page: what else the invite says, then [day], the day it falls on
 * with the invite in the middle, above the same answers. [progress] is how far it has grown, and
 * tapping the item runs [onFold]. The day scrolls where it does not fit.
 */
@Composable
public fun InviteCard(
    content: InviteContent,
    day: InviteDay?,
    progress: () -> Float,
    onFold: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GrownCard(
        progress,
        modifier,
        top = {
            InviteTitle(content, open = true, onFold, Modifier.unwrapping(progress)) { GrownDetail(content, progress) }
        },
        footer = { InviteAnswerRow(content.footer) },
    ) {
        Column {
            InviteDetails(content)
            if (day != null) DayTimeline(day, Modifier.weight(1f, fill = false))
        }
    }
}

/** The item itself. A step's button takes the chevron's place, and the item still opens. */
@Composable
private fun InviteTitle(
    content: InviteContent,
    open: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detail: @Composable () -> Unit,
) {
    val step = content.footer as? InviteStep
    MailItem(
        Res.drawable.symbol_event,
        step?.note ?: content.title,
        modifier = modifier,
        detail = { content.calendar?.takeIf { it.asDetail }?.let { CalendarLabel(it) } ?: detail() },
        action = step?.action,
        open = open.takeIf { step == null },
        onClickLabel = if (open) "Hide the event" else "Show the event",
        onClick = onClick,
        rows = itemRows(whole = false, open),
    )
}

/** Opens the room for the lines only the open card shows as it grows, from the height of the folded item. */
private fun Modifier.unwrapping(progress: () -> Float): Modifier =
    clipToBounds().layout { measurable, constraints ->
        val full = measurable.measure(constraints)
        val rows = ReadTokens.itemTitleLineHeight.roundToPx() + ReadTokens.lineTextLineHeight.roundToPx()
        val folded = max(rows + ReadTokens.itemTextMargin.roundToPx() * 2, ReadTokens.itemHeight.roundToPx())
        layout(full.width, lerp(min(folded, full.height), full.height, progress())) { full.place(0, 0) }
    }

/** The short detail of the folded item, which gives way to how the invite fits into the day. */
@Composable
private fun GrownDetail(
    content: InviteContent,
    progress: () -> Float,
) {
    val fit = content.fit
    Box {
        content.detail?.let { detail ->
            val leaving = if (fit == null) Modifier else Modifier.clearAndSetSemantics {}
            val fading = leaving.graphicsLayer { alpha = if (fit == null) 1f else 1f - progress() }
            ItemText(detail, fading, maxLines = Int.MAX_VALUE)
        }
        fit?.let { ItemText(it, Modifier.graphicsLayer { alpha = progress() }, maxLines = Int.MAX_VALUE) }
    }
}

@Composable
private fun InviteAnswerRow(footer: InviteFooter?) {
    if (footer is InviteAnswers) AnswerRow(footer.answers)
}

/** What the item has no room for: the time where a note took its place, the place, and the calendar. */
@Composable
private fun InviteDetails(content: InviteContent) {
    val calendar = content.calendar?.takeUnless { it.asDetail }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(
                start = itemTextStart,
                end = ReadTokens.itemEnd,
                bottom = if (calendar?.onPick == null) InviteTokens.linesBottom else 0.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(InviteTokens.lineGap),
    ) {
        if ((content.footer as? InviteStep)?.note != null) InviteText(content.title)
        content.lines.forEach { InviteText(it.text, decoration = if (it.struck) TextDecoration.LineThrough else null) }
        if (calendar != null) {
            CalendarLabel(
                calendar,
                if (calendar.onPick == null) Modifier else Modifier.heightIn(min = InviteTokens.calendarHeight),
            )
        }
    }
}

@Composable
private fun InviteText(
    text: String,
    decoration: TextDecoration? = null,
) = Text(
    text,
    color = OtusColors.text2,
    fontSize = ReadTokens.lineTextSize,
    lineHeight = ReadTokens.lineTextLineHeight,
    style = panelTextStyle(),
    textDecoration = decoration,
)

/** The calendar's dot and name, a button where another calendar can be picked. */
@Composable
private fun CalendarLabel(
    calendar: InviteCalendarLabel,
    modifier: Modifier = Modifier,
) {
    val pick = calendar.onPick
    Row(
        if (pick == null) {
            modifier
        } else {
            Modifier.clickable(onClickLabel = "Choose a calendar", role = Role.Button, onClick = pick).then(modifier)
        },
        horizontalArrangement = Arrangement.spacedBy(InviteTokens.calendarGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(InviteTokens.calendarDot).background(calendar.color.mark, CircleShape))
        FadingText(
            calendar.name,
            Modifier.weight(1f, fill = false),
            OtusColors.text1,
            ReadTokens.lineTextSize,
            lineHeight = ReadTokens.lineTextLineHeight,
        )
        if (pick != null) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(Res.drawable.symbol_expand_more, size = InviteTokens.calendarChevron)
            }
        }
    }
}
