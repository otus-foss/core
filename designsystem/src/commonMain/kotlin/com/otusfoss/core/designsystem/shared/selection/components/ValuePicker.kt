package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.LeadingSymbol
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonPillFrame
import com.otusfoss.core.designsystem.shared.people.components.PersonPillSize
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.people.PersonPillTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A filled field the user taps to change its [value]: the [keyword] that says what the value is, the
 * value, and a down chevron. With an [avatar] the value is a person, in a pill. The whole picker is
 * one target that calls [onClick], where the app opens its choices, for example a folder sheet.
 * Screen readers hear "[keyword] [value], change". A disabled picker dims and ignores taps. It fits
 * its content; with `Modifier.fillMaxWidth()` it fills the width and the chevron sits at its end.
 */
@Composable
public fun ValuePicker(
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    keyword: String? = null,
    avatar: ChipAvatar? = null,
    icon: DrawableResource? = null,
    enabled: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    val label = valuePickerLabel(value, keyword)
    val quiet = if (enabled) OtusColors.text2 else OtusColors.text3
    val shape = SmoothCornerShape(FormTokens.pickerRadius)
    BoxWithConstraints(
        modifier
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = label },
    ) {
        // A caller that fixes the width, such as with fillMaxWidth, moves the chevron to the end.
        val fill = constraints.hasBoundedWidth && constraints.minWidth == constraints.maxWidth
        CompositionLocalProvider(LocalContentColor provides if (enabled) OtusColors.text1 else OtusColors.text3) {
            Row(
                Modifier
                    .controlPressFeedback(interactions, shape)
                    .controlSurface(shape)
                    .heightIn(min = FormTokens.fieldHeight)
                    .padding(horizontal = FormTokens.fieldInset),
                horizontalArrangement = Arrangement.spacedBy(PersonPillTokens.gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (keyword != null) Keyword(keyword, quiet)
                if (icon != null) LeadingSymbol(icon, SettingTokens.iconSize, enabled)
                Box(Modifier.weight(1f, fill = fill)) { PickedValue(value, avatar) }
                CompositionLocalProvider(LocalContentColor provides quiet) {
                    Symbol(Res.drawable.symbol_expand_more, size = SettingTokens.chevronSize)
                }
            }
        }
    }
}

@Composable
private fun PickedValue(
    value: String,
    avatar: ChipAvatar?,
) {
    if (avatar == null) {
        FadingText(value, Modifier)
    } else {
        CompositionLocalProvider(LocalOnSelectedFill provides true) {
            PersonPillFrame(value, avatar, PersonPillSize.Compact, Modifier, description = null)
        }
    }
}

/** What a screen reader says for a [ValuePicker], such as "Move to Receipts, change". */
internal fun valuePickerLabel(
    value: String,
    keyword: String?,
): String = listOfNotNull(keyword, value).joinToString(" ") + ", change"
