package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * An invite in one [ContextLine], with the answers in a row under it, or its one step as the line's
 * button. Tapping the line runs [onOpen], which grows it into an [InviteCard].
 */
@Composable
public fun InviteLine(
    content: InviteContent,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        InviteTitle(content, open = false, onOpen)
        InviteAnswerRow(content.footer)
    }
}

/**
 * An [InviteLine] grown over the page: what else the invite says, then [day], the day it falls on
 * with the invite in the middle, above the same answers. [progress] is how far it has grown, and
 * tapping the line runs [onFold]. The day scrolls where it does not fit.
 */
@Composable
public fun InviteCard(
    content: InviteContent,
    day: InviteDay?,
    progress: () -> Float,
    onFold: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GrownLine(
        progress,
        modifier,
        line = { InviteTitle(content, open = true, onFold) },
        footer = { InviteAnswerRow(content.footer) },
    ) {
        Column {
            InviteDetails(content)
            if (day != null) DayTimeline(day, Modifier.weight(1f, fill = false))
        }
    }
}

/** The line itself. A step's button takes the chevron's place, and the line still opens. */
@Composable
private fun InviteTitle(
    content: InviteContent,
    open: Boolean,
    onClick: () -> Unit,
) {
    val step = content.footer as? InviteStep
    ContextLine(
        Res.drawable.symbol_event,
        step?.note ?: content.title,
        detail = content.detail,
        action = step?.action,
        open = open.takeIf { step == null },
        onClickLabel = if (open) "Hide the event" else "Show the event",
        onClick = onClick,
    )
}

@Composable
private fun InviteAnswerRow(footer: InviteFooter?) {
    if (footer is InviteAnswers) AnswerRow(footer.answers)
}

/** What the line has no room for: the time where a note took its place, the place, the calendar and the fit. */
@Composable
private fun InviteDetails(content: InviteContent) {
    val fit = content.fit
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = lineTextStart, end = ReadTokens.lineStart, bottom = Spacing.s),
        verticalArrangement = Arrangement.spacedBy(InviteTokens.lineGap),
    ) {
        if ((content.footer as? InviteStep)?.note != null) InviteText(content.title)
        content.lines.forEach { InviteText(it.text, decoration = if (it.struck) TextDecoration.LineThrough else null) }
        if (fit != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ColorBar(fit.color, Modifier.height(InviteTokens.barHeight))
                InviteText(fit.text, color = OtusColors.text1)
            }
        }
        content.calendar?.let { CalendarLabel(it) }
    }
}

@Composable
private fun InviteText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = OtusColors.text2,
    decoration: TextDecoration? = null,
) {
    Text(
        text,
        modifier,
        color = color,
        fontSize = ReadTokens.lineTextSize,
        lineHeight = InviteTokens.lineHeight,
        style = panelTextStyle(),
        textDecoration = decoration,
    )
}

/** The calendar's dot and name, a button where another calendar can be picked. */
@Composable
private fun CalendarLabel(calendar: InviteCalendarLabel) {
    val pick = calendar.onPick
    Row(
        if (pick == null) {
            Modifier
        } else {
            Modifier
                .clickable(onClickLabel = "Choose a calendar", role = Role.Button, onClick = pick)
                .heightIn(min = Sizes.touchTarget)
        },
        horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(InviteTokens.calendarDot).background(calendar.color.solid, CircleShape))
        InviteText(calendar.name)
    }
}

/** The bar in a calendar's [color] before what belongs to it. The caller sets its height. */
@Composable
internal fun ColorBar(
    color: FolderColor,
    modifier: Modifier,
) {
    Box(modifier.width(InviteTokens.barWidth).background(color.solid, CircleShape))
}

/** The calendar's color, or `text2` for a calendar without one. */
internal val FolderColor.solid: Color
    get() = tint ?: OtusColors.text2
