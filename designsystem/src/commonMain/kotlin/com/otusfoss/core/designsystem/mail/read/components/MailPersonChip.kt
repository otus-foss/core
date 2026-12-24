package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.MailDetailsTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * A person a mail is from or went to, as their avatar and name on a `selectedFill` chip. With
 * [onClick] the chip is a button, such as to show who they are; Compose widens it to a 48 dp touch
 * target without taking more room. Without it, screen readers read it once, as text.
 */
@Composable
internal fun MailPersonChip(
    person: Recipient,
    onClick: (() -> Unit)?,
) {
    val action =
        if (onClick == null) {
            Modifier.semantics(mergeDescendants = true) {}
        } else {
            Modifier.clickable(role = Role.Button, onClick = onClick)
        }
    Row(
        Modifier
            .heightIn(min = Sizes.chipHeight)
            .clip(ChipShape)
            .background(OtusColors.selectedFill)
            .then(action)
            .semantics { contentDescription = person.description }
            .padding(start = MailDetailsTokens.chipStart, end = MailDetailsTokens.chipEnd),
        horizontalArrangement = Arrangement.spacedBy(MailDetailsTokens.chipGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalOnSelectedFill provides true) {
            PersonAvatar(person.avatar, MailDetailsTokens.chipAvatarSize)
        }
        FadingText(person.name, Modifier, OtusColors.text1, TypeScale.body)
    }
}

private val ChipShape = RoundedCornerShape(MailDetailsTokens.chipRadius)
