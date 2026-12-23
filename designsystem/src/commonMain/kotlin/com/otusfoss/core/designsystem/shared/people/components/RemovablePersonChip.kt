package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_close
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * A picked person in a filter, such as a sender on a
 * [PeopleLine][com.otusfoss.core.designsystem.shared.filters.components.PeopleLine]: a `selectedFill` capsule with
 * the [person]'s avatar, name, and a ✕ that calls [onRemove]. Only the ✕ reacts to taps, so a tap
 * on the rest reaches the line; screen readers hear it as "Remove Grace Hopper".
 */
@Composable
internal fun RemovablePersonChip(
    person: Recipient,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier.heightIn(min = Sizes.chipHeight),
        shape = CircleShape,
        color = OtusColors.selectedFill,
        contentColor = OtusColors.text1,
        border = BorderStroke(Sizes.borderWidth, OtusColors.selectedFill),
    ) {
        Row(
            Modifier.height(IntrinsicSize.Min).padding(start = ControlTokens.chipIconGap),
            horizontalArrangement = Arrangement.spacedBy(ControlTokens.chipIconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalOnSelectedFill provides true) {
                PersonAvatar(person.avatar, ControlTokens.chipAvatarSize, Modifier.clearAndSetSemantics {})
            }
            FadingText(
                person.name,
                Modifier.widthIn(max = ControlTokens.chipNameMaxWidth).clearAndSetSemantics {},
                fontSize = TypeScale.label,
            )
            // Compose widens this small target to 48 dp for touch, without making the chip taller.
            Box(
                Modifier
                    .fillMaxHeight()
                    .clickable(role = Role.Button, onClick = onRemove)
                    .semantics { contentDescription = "Remove ${person.name}" }
                    .padding(start = Spacing.iconGap, end = ControlTokens.chipPadding),
                contentAlignment = Alignment.Center,
            ) { Symbol(Res.drawable.symbol_close, size = ControlTokens.chipIconSize) }
        }
    }
}
