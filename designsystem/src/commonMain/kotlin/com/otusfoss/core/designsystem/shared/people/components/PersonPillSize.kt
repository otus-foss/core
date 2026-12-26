package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.people.PersonPillTokens

/** How big a person pill is: [Compact] among the facts of a mail, or [Regular], like a recipient chip. */
internal enum class PersonPillSize(
    val height: Dp,
    val avatar: Dp,
    val start: Dp,
    val end: Dp,
) {
    Compact(
        Sizes.chipHeight,
        PersonPillTokens.compactAvatarSize,
        PersonPillTokens.compactStart,
        PersonPillTokens.compactEnd,
    ),
    Regular(
        PersonPillTokens.recipientHeight,
        PersonPillTokens.recipientAvatarSize,
        PersonPillTokens.recipientStart,
        PersonPillTokens.recipientEnd,
    ),
}
