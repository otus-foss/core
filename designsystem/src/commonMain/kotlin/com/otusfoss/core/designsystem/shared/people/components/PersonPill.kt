package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.shapes.controlIsLight
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.people.PersonPillTokens

/**
 * A person's [avatar] and [name] in a filled pill, read as one item by screen readers, as
 * [description] when given. With [onClick] it is a button inside a 48 dp touch target, which makes
 * it take more room than the pill it shows.
 */
@Composable
internal fun PersonPill(
    name: String,
    avatar: ChipAvatar,
    size: PersonPillSize,
    modifier: Modifier = Modifier,
    description: String? = null,
    onClick: (() -> Unit)? = null,
) {
    if (onClick == null) {
        PersonPillFrame(
            name,
            avatar,
            size,
            modifier.semantics(mergeDescendants = true) {},
            description,
        )
    } else {
        val interactions = remember { MutableInteractionSource() }
        Box(
            modifier
                .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
                .clickable(interactions, indication = null, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            PersonPillFrame(
                name,
                avatar,
                size,
                Modifier.controlPressFeedback(interactions),
                description,
            )
        }
    }
}

/**
 * The pill itself. [action] goes on the pill inside its border, for a caller that makes the pill
 * itself the button, such as a [RecipientChip] in a compact line of chips. Compose widens the touch
 * area of such a pill to 48 dp without making it take more room.
 */
@Composable
internal fun PersonPillFrame(
    name: String,
    avatar: ChipAvatar,
    size: PersonPillSize,
    modifier: Modifier,
    description: String?,
    action: Modifier = Modifier,
) {
    Row(
        modifier
            // A minimum, so a large name grows the pill instead of being cut.
            .heightIn(min = size.height)
            .controlSurface(CircleShape)
            .clip(CircleShape)
            .then(action)
            .semantics { if (description != null) contentDescription = description }
            .padding(start = size.start, end = size.end),
        horizontalArrangement = Arrangement.spacedBy(PersonPillTokens.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalOnSelectedFill provides controlIsLight) {
            PersonAvatar(avatar, size.avatar)
        }
        FadingText(name, Modifier, Color.Unspecified)
    }
}
