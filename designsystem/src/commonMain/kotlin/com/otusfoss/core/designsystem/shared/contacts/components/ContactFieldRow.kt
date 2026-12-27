package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_star
import com.otusfoss.core.designsystem.resources.symbol_star_fill
import com.otusfoss.core.designsystem.resources.symbol_unfold_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.input.elements.FadingField
import com.otusfoss.core.designsystem.shared.input.elements.InputIcon
import com.otusfoss.core.designsystem.shared.input.elements.InputKind
import com.otusfoss.core.designsystem.shared.input.elements.RemoveFieldButton
import com.otusfoss.core.designsystem.shared.input.elements.inputFrame
import com.otusfoss.core.designsystem.shared.overlays.components.OptionsItem
import com.otusfoss.core.designsystem.shared.overlays.components.OptionsMenu
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.shared.rows.components.TrailingIcons
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.people.ContactTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * What a [ContactFieldRow] shows besides its value: the [label] button and the [labelChoices] it
 * opens, such as Work or Personal, a [placeholder], the keyboard [kind], an [icon] that names the
 * kind of value as the contact page does, such as a phone, and an [error], such as an address that
 * is not valid.
 */
public class ContactFieldLook(
    public val label: String,
    public val labelChoices: List<OptionsItem>,
    public val placeholder: String = "",
    public val kind: InputKind = InputKind.Text,
    public val icon: DrawableResource? = null,
    public val error: String? = null,
)

/** A [ContactFieldRow]'s star: whether the field is the primary one Mail uses first, and what tapping it does. */
public class PrimaryStar(
    public val on: Boolean,
    public val onClick: () -> Unit,
)

/**
 * One editable address or number of a contact: the field, the label button, and, with [primary],
 * a star, in the accent on the primary field. [onRemove]
 * puts a ✕ at the end that removes the field. [description] names the field to screen readers,
 * such as "Email 2". [look]'s error shows below the field once focus leaves it, so it never
 * interrupts typing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun ContactFieldRow(
    value: String,
    onValueChange: (String) -> Unit,
    description: String,
    look: ContactFieldLook,
    modifier: Modifier = Modifier,
    primary: PrimaryStar? = null,
    onRemove: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.inputFrame(endsWithButton = primary != null || onRemove != null),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (look.icon != null) InputIcon(look.icon)
            // The label moves under the field where both do not fit beside the buttons.
            FlowRow(Modifier.weight(1f)) {
                val middle = Modifier.align(Alignment.CenterVertically)
                val field = middle.weight(1f).widthIn(min = ContactTokens.fieldMinWidth)
                FieldText(value, onValueChange, description, look, field) { focused = it }
                LabelButton(look.label, description, look.labelChoices, middle)
            }
            TrailingButtons(description, primary, onRemove)
        }
        FieldError(look.error.takeUnless { focused })
    }
}

/** [error] below a field, whose space opens and closes as it comes and goes. */
@Composable
private fun FieldError(error: String?) {
    // The last error stays while its line closes.
    var last by remember { mutableStateOf(error) }
    if (error != null) last = error
    Collapsible(error != null) {
        Text(
            last.orEmpty(),
            Modifier.padding(start = FormTokens.fieldInset, end = FormTokens.fieldInset, top = Spacing.iconGap),
            style = panelTextStyle(),
            color = OtusColors.text2,
            fontSize = ContactTokens.detailSize,
        )
    }
}

/** The text of a [ContactFieldRow], which reports through [onFocus] whether it has focus. */
@Composable
private fun FieldText(
    value: String,
    onValueChange: (String) -> Unit,
    description: String,
    look: ContactFieldLook,
    modifier: Modifier,
    onFocus: (Boolean) -> Unit,
) {
    val style = panelTextStyle()
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.onFocusChanged { onFocus(it.isFocused) }.semantics { contentDescription = description },
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(OtusColors.accentLight),
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = look.kind.keyboardType),
        decorationBox = { field ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) FadingText(look.placeholder, Modifier, OtusColors.text2)
                FadingField(field)
            }
        },
    )
}

/**
 * The star and ✕ of a [ContactFieldRow], each in its own 48 dp slot, side by side as [TrailingIcons]
 * lays them out, so neither target covers the other.
 */
@Composable
private fun TrailingButtons(
    description: String,
    primary: PrimaryStar?,
    onRemove: (() -> Unit)?,
) {
    TrailingIcons(
        first = primary?.let { star -> { StarButton(star, description) } },
        last = onRemove?.let { remove -> { RemoveFieldButton("Remove $description", remove) } },
    )
}

/** The star that marks the field primary, filled and in the accent while it is. */
@Composable
private fun StarButton(
    star: PrimaryStar,
    field: String,
) {
    val name = if (star.on) "$field is primary" else "Make $field primary"
    IconButton(name, star.onClick, look = IconButtonLook.Bare) {
        CompositionLocalProvider(LocalContentColor provides if (star.on) OtusColors.accentLight else OtusColors.text2) {
            Symbol(if (star.on) Res.drawable.symbol_star_fill else Res.drawable.symbol_star)
        }
    }
}

/**
 * The label of a [ContactFieldRow], with arrows that say it opens [choices] below it. It sits in a
 * 48 dp touch target, which shows the press only on the label.
 */
@Composable
private fun LabelButton(
    label: String,
    field: String,
    choices: List<OptionsItem>,
    modifier: Modifier,
) {
    var open by remember { mutableStateOf(false) }
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .sizeIn(minWidth = Sizes.touchTarget, minHeight = Sizes.touchTarget)
            .clickable(interactionSource = interactions, indication = null, role = Role.Button) { open = true }
            .semantics { contentDescription = "$field label: $label. Change" },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.controlPressFeedback(interactions).padding(horizontal = Spacing.iconGap),
            horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                Modifier.weight(1f, fill = false),
                color = OtusColors.text2,
                fontSize = ContactTokens.detailSize,
                style = panelTextStyle(),
            )
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(Res.drawable.symbol_unfold_more, size = ContactTokens.labelArrowsSize)
            }
        }
        OptionsMenu(choices, open) { open = false }
    }
}
