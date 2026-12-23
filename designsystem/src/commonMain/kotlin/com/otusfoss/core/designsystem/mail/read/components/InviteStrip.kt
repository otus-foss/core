package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.otusfoss.core.designsystem.shared.controls.components.StripChevron
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.rows.components.StripCard
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * An invite in a strip above the action bar: when and where it is, how it fits into the day, and
 * the answers. Tapping its text runs [onOpen], which grows it into an [InviteCard] that shows the
 * day; without [onOpen] there is no day to show and no chevron.
 */
@Composable
public fun InviteStrip(
    content: InviteContent,
    onOpen: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    StripCard(modifier) {
        InviteDetails(
            content,
            withFit = true,
            Modifier.then(
                if (onOpen == null) {
                    Modifier
                } else {
                    Modifier.clickable(onClickLabel = "Show the day", role = Role.Button, onClick = onOpen)
                },
            ),
            chevronUp = if (onOpen == null) null else true,
        )
        InviteFooterRow(content.footer)
    }
}

/**
 * The text of an invite. Folded, the chevron ends the last line; unfolded, it follows the calendar
 * in the header, where the finger that folds the card expects it.
 */
@Composable
internal fun InviteDetails(
    content: InviteContent,
    withFit: Boolean,
    modifier: Modifier = Modifier,
    chevronUp: Boolean? = null,
) {
    val fit = content.fit.takeIf { withFit }
    val lines = content.lines.size + if (fit == null) 0 else 1
    val chevronLine = if (chevronUp == true) lines else 0
    val chevron: @Composable (Int) -> Unit = { line ->
        if (chevronUp != null && line == chevronLine) StripChevron(chevronUp)
    }
    Column(
        modifier
            .fillMaxWidth()
            .padding(start = InviteTokens.textStart, end = InviteTokens.textEnd, top = InviteTokens.textTop),
        verticalArrangement = Arrangement.spacedBy(InviteTokens.lineGap),
    ) {
        InviteRow {
            InviteText(content.title, OtusColors.text1, Modifier.weight(1f), FontWeight.SemiBold)
            content.calendar?.let { CalendarLabel(it) }
            chevron(0)
        }
        content.lines.forEachIndexed { index, line ->
            InviteRow {
                val decoration = if (line.struck) TextDecoration.LineThrough else null
                InviteText(line.text, OtusColors.text2, Modifier.weight(1f), decoration = decoration)
                chevron(index + 1)
            }
        }
        if (fit != null) {
            InviteRow {
                ColorBar(fit.color, Modifier.height(InviteTokens.barHeight))
                InviteText(fit.text, OtusColors.text1, Modifier.weight(1f))
                chevron(lines)
            }
        }
    }
}

@Composable
private fun InviteRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun InviteText(
    text: String,
    color: Color,
    modifier: Modifier,
    weight: FontWeight = FontWeight.Normal,
    decoration: TextDecoration? = null,
) {
    Text(
        text,
        modifier,
        color = color,
        fontSize = TypeScale.label,
        fontWeight = weight,
        lineHeight = InviteTokens.lineHeight,
        style = panelTextStyle(),
        textDecoration = decoration,
    )
}

/** The calendar's dot and name. The touch target grows past the text on its own. */
@Composable
private fun CalendarLabel(calendar: InviteCalendarLabel) {
    val pick = calendar.onPick
    Row(
        if (pick == null) {
            Modifier
        } else {
            Modifier.clickable(onClickLabel = "Choose a calendar", role = Role.Button, onClick = pick)
        },
        horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(InviteTokens.calendarDot).background(calendar.color.solid, CircleShape))
        FadingText(
            calendar.name,
            Modifier.widthIn(max = InviteTokens.calendarNameMaxWidth),
            OtusColors.text2,
            TypeScale.label,
        )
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
