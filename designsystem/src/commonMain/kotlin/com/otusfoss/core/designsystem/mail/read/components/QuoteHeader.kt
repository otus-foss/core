package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
    Row(
        Modifier.heightIn(min = ReadTokens.quoteHeaderHeight),
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.quoteHeaderGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (person != null) QuoteAuthorName(person, onPerson, Modifier.weight(1f, fill = false))
        if (shown.isBlank()) return@Row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                shown,
                style = panelTextStyle(),
                color = OtusColors.text2,
                fontSize = ReadTokens.quoteLabelSize,
                maxLines = 1,
            )
            if (fullDate.isNotBlank() && fullDate != date) DateToggle(full) { full = !full }
        }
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
