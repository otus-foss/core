package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.shared.rows.components.CollapsibleValue
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * What an [InviteItem] has no room for: the time where a note took its place, the place, and the calendar,
 * which folds away once an answer moves it under the title. They begin [start] in from the card.
 */
@Composable
internal fun InviteDetails(
    content: InviteContent,
    start: Dp,
) {
    val time = content.title.takeIf { (content.footer as? InviteStep)?.note != null }
    val lines = listOfNotNull(time?.let { InviteLine(it) }) + content.lines
    val calendar = content.calendar?.takeUnless { it.asDetail }
    val bottom by animateDpAsState(
        if (calendar?.onPick == null) InviteTokens.linesBottom else 0.dp,
        motionTween(),
        label = "Invite bottom",
    )
    Collapsible(lines.isNotEmpty() || calendar != null) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = start, top = ReadTokens.itemStart, end = ReadTokens.itemEnd, bottom = bottom),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(InviteTokens.lineGap),
            ) { lines.forEach { InviteText(it) } }
            CollapsibleValue(calendar) {
                Box(Modifier.padding(top = if (lines.isEmpty()) 0.dp else InviteTokens.lineGap)) {
                    CalendarLabel(it, minHeight = if (it.onPick == null) 0.dp else InviteTokens.calendarHeight)
                }
            }
        }
    }
}

@Composable
private fun InviteText(line: InviteLine) =
    Text(
        line.text,
        color = OtusColors.text2,
        fontSize = ReadTokens.lineTextSize,
        lineHeight = ReadTokens.lineTextLineHeight,
        style = panelTextStyle(),
        textDecoration = if (line.struck) TextDecoration.LineThrough else null,
    )

/** The calendar's dot and name, a button at least [minHeight] high where another calendar can be picked. */
@Composable
internal fun CalendarLabel(
    calendar: InviteCalendarLabel,
    minHeight: Dp = 0.dp,
) {
    Row(
        Modifier.picks(calendar.onPick).heightIn(min = minHeight),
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
        if (calendar.onPick != null) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(Res.drawable.symbol_expand_more, size = InviteTokens.calendarChevron)
            }
        }
    }
}

private fun Modifier.picks(onPick: (() -> Unit)?): Modifier =
    if (onPick == null) this else clickable(onClickLabel = "Choose a calendar", role = Role.Button, onClick = onPick)
