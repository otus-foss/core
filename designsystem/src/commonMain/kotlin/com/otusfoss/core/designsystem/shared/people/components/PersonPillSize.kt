package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.people.PersonPillTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens

/** How big a person pill is: [Small] inside text, such as a quote's author, or [Regular], like a recipient chip. */
internal enum class PersonPillSize(
    val height: Dp,
    val avatar: Dp,
    val start: Dp,
    val end: Dp,
    val gap: Dp,
    val textSize: TextUnit,
) {
    Small(
        PersonPillTokens.quoteHeight,
        PersonPillTokens.quoteAvatarSize,
        PersonPillTokens.quoteStart,
        ControlTokens.chipPadding,
        StripTokens.glyphGap,
        PersonPillTokens.quoteTextSize,
    ),
    Regular(
        PersonPillTokens.recipientHeight,
        PersonPillTokens.recipientAvatarSize,
        PersonPillTokens.recipientStart,
        PersonPillTokens.recipientEnd,
        PersonPillTokens.recipientGap,
        TextUnit.Unspecified,
    ),
}
