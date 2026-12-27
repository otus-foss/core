package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainWidth
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Who wrote a quote and when: the [person], which [onPerson] opens, and the [date], with a button
 * that shows [fullDate] when it says more. Without a person, the date alone.
 */
@Composable
internal fun QuoteHeader(
    person: NamedAvatar?,
    date: String,
    fullDate: String,
    onPerson: (() -> Unit)?,
) {
    var full by remember(date, fullDate) { mutableStateOf(false) }
    val shown = if (full) fullDate else date
    AuthorAndDate(
        mayStack = full,
        author = { if (person != null) QuoteAuthorName(person, onPerson, Modifier) },
        date = {
            if (shown.isNotBlank()) {
                QuoteDate(shown, expandable = fullDate.isNotBlank() && fullDate != date, full) {
                    full =
                        !full
                }
            }
        },
    )
}

/**
 * The [author] with the [date] after it, centered on one line. With [mayStack], a date too wide to
 * stand beside the whole author goes under it instead.
 */
@Composable
private fun AuthorAndDate(
    mayStack: Boolean,
    author: @Composable () -> Unit,
    date: @Composable () -> Unit,
) {
    // Each in a box, so a missing one still measures, at no size.
    Layout(listOf({ Box { author() } }, { Box { date() } })) { (authors, dates), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gap = ReadTokens.quoteHeaderGap.roundToPx()
        val whole = authors.single().maxIntrinsicWidth(Constraints.Infinity)
        val wanted = whole + gap + dates.single().maxIntrinsicWidth(Constraints.Infinity)
        val stacked = mayStack && whole > 0 && wanted > constraints.maxWidth
        val stamp = dates.single().measure(loose)
        val room = if (stacked) constraints.maxWidth else (constraints.maxWidth - stamp.width - gap).coerceAtLeast(0)
        val name = authors.single().measure(loose.copy(maxWidth = room))
        val beside = if (stacked || name.width == 0) 0 else name.width + gap
        val line = maxOf(ReadTokens.quoteHeaderHeight.roundToPx(), name.height, if (stacked) 0 else stamp.height)
        val width = constraints.constrainWidth(maxOf(name.width, beside + stamp.width))
        layout(width, if (stacked) line + stamp.height else line) {
            name.placeRelative(0, Alignment.CenterVertically.align(name.height, line))
            stamp.placeRelative(beside, if (stacked) line else Alignment.CenterVertically.align(stamp.height, line))
        }
    }
}

/** The [date], with the button for the full one if it is [expandable], which keeps its room beside long text. */
@Composable
private fun QuoteDate(
    date: String,
    expandable: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            date,
            Modifier.weight(1f, fill = false),
            style = panelTextStyle(),
            color = OtusColors.text2,
            fontSize = ReadTokens.quoteLabelSize,
        )
        if (expandable) DateToggle(expanded, onToggle)
    }
}

/** The [person]'s avatar and name. Compose widens their touch area to 48 dp without making them taller. */
@Composable
private fun QuoteAuthorName(
    person: NamedAvatar,
    onClick: (() -> Unit)?,
    modifier: Modifier,
) {
    Row(
        modifier.then(
            if (onClick == null) {
                Modifier.semantics(mergeDescendants = true) {}
            } else {
                Modifier.clickable(role = Role.Button, onClick = onClick)
            },
        ),
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.quoteHeaderGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonAvatar(person.avatar, ReadTokens.quoteAvatarSize)
        FadingText(person.name, Modifier, OtusColors.text1, ReadTokens.quoteLabelSize, FontWeight.Medium)
    }
}

/**
 * A small chevron button after a date that shows it in full, pointing on while the date is short
 * and back once it is [expanded]. Compose widens its touch area to 48 dp without making it taller.
 */
@Composable
private fun DateToggle(
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides OtusColors.text3) {
        Box(
            Modifier
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics { contentDescription = if (expanded) "Show short date" else "Show full date" }
                .rotate(if (expanded) HALF_TURN else 0f),
        ) { Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true, size = ReadTokens.quoteDateToggle) }
    }
}

private const val HALF_TURN = 180f
