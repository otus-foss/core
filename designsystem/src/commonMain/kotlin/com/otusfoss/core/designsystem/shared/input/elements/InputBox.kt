package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.controls.elements.sidewaysFade
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * The rounded box every form field draws, filled as a [controlSurface]. A field that [endsWithButton]
 * keeps less inset at its end, since the button's touch target already spaces it from the edge.
 */
@Composable
internal fun Modifier.inputFrame(endsWithButton: Boolean): Modifier {
    val shape = SmoothCornerShape(SheetTokens.rowRadius)
    return fillMaxWidth()
        .heightIn(min = FormTokens.fieldHeight)
        .controlSurface(shape)
        .padding(start = FormTokens.fieldInset, end = if (endsWithButton) Spacing.iconGap else FormTokens.fieldInset)
}

/** A field's `text2` icon before its text, such as a note's. */
@Composable
internal fun InputIcon(icon: DrawableResource) {
    CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
        Box(Modifier.padding(end = SheetTokens.gap)) { Symbol(icon) }
    }
}

/**
 * A green check when [valid], or a red circled exclamation mark, at a field's end. The mark is drawn only; the
 * field reads its state to screen readers. The palette has no status colors, so it
 * takes the Green and Red folder shades, which reach 3:1 contrast on `bgDark` in every theme.
 */
@Composable
private fun ValidityMark(valid: Boolean) {
    val color = if (valid) FolderColor.Green else FolderColor.Red
    CompositionLocalProvider(LocalContentColor provides (color.tint ?: OtusColors.text2)) {
        Box(Modifier.padding(start = SheetTokens.gap)) {
            Symbol(if (valid) Res.drawable.symbol_check else Res.drawable.symbol_error)
        }
    }
}

/** "Show" or "Hide" at a password field's end, one touch target tall, which says what a tap does. */
@Composable
private fun RevealButton(
    revealed: Boolean,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        Modifier
            .heightIn(min = Sizes.touchTarget)
            .clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
            .controlPressFeedback(interactions)
            .padding(horizontal = SheetTokens.gap)
            .semantics { contentDescription = if (revealed) "Hide password" else "Show password" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (revealed) "Hide" else "Show",
            style = panelTextStyle(),
            color = OtusColors.accentLight,
            fontSize = SheetTokens.detailSize,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * A single-line text field in an [inputFrame], read to screen readers as [description], with
 * [look]'s placeholder and icon, and with [onRemove], a ✕ at its end that removes the field. A
 * password field ends with a button that shows or hides what was typed. One that [startsFocused] takes
 * the focus as it appears, with the cursor after its text.
 */
@Composable
internal fun InputBox(
    value: String,
    onValueChange: (String) -> Unit,
    description: String,
    look: InputLook,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    startsFocused: Boolean = false,
) {
    val style = panelTextStyle()
    val password = look.kind == InputKind.Password
    if (password) HideOverlayWindows()
    // Not saved: a recreated screen hides the password again.
    var revealed by remember { mutableStateOf(false) }
    val text = rememberFieldText(value, onValueChange)
    val field = rememberFieldScroll(text.state, rememberScrollState(), ControlTokens.labelFade)
    val focus = remember { FocusRequester() }
    if (startsFocused) LaunchedEffect(focus) { focus.requestFocus() }
    val fieldModifier =
        modifier
            .fillMaxWidth()
            .focusRequester(focus)
            .reportingTouches(field)
            .onFocusChanged { field.focused = it.isFocused }
            .semantics {
                contentDescription = description
                val type = look.kind.contentType
                if (type != null) contentType = type
                when (look.valid) {
                    true -> stateDescription = "Valid"
                    false -> error("Not valid")
                    null -> Unit
                }
            }
    val decorator =
        TextFieldDecorator { input ->
            Row(Modifier.inputFrame(onRemove != null || password), verticalAlignment = Alignment.CenterVertically) {
                val icon = look.icon
                if (icon != null) InputIcon(icon)
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) FadingText(look.placeholder, Modifier, OtusColors.text2)
                    FadingSides(field, input)
                }
                val valid = look.valid
                if (valid != null) ValidityMark(valid)
                if (password) RevealButton(revealed) { revealed = !revealed }
                if (onRemove != null) RemoveFieldButton("Remove $description", onRemove)
            }
        }
    EditableText(text, field, look.kind, revealed, fieldModifier, decorator)
}

/**
 * The text field itself, in [decorator]'s frame: a secure one for a password, hidden unless
 * [revealed]. Either scrolls through [field] and yields a sideways swipe while its text fits.
 */
@Composable
private fun EditableText(
    text: FieldText,
    field: FieldScroll,
    kind: InputKind,
    revealed: Boolean,
    modifier: Modifier,
    decorator: TextFieldDecorator,
) {
    val style = panelTextStyle()
    val keyboard = KeyboardOptions(autoCorrectEnabled = false, keyboardType = kind.keyboardType)
    val cursor = SolidColor(OtusColors.accentLight)
    val fits by remember(field) { derivedStateOf { field.scroll.maxValue == 0 } }
    YieldSwipes(yields = fits) {
        if (kind == InputKind.Password) {
            BasicSecureTextField(
                state = text.state,
                modifier = modifier,
                inputTransformation = text.input,
                textStyle = style,
                keyboardOptions = keyboard,
                onTextLayout = { field.layout = it },
                cursorBrush = cursor,
                decorator = decorator,
                textObfuscationMode = if (revealed) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                scrollState = field.scroll,
            )
        } else {
            BasicTextField(
                state = text.state,
                modifier = modifier,
                inputTransformation = text.input,
                textStyle = style,
                keyboardOptions = keyboard,
                lineLimits = TextFieldLineLimits.SingleLine,
                onTextLayout = { field.layout = it },
                cursorBrush = cursor,
                decorator = decorator,
                scrollState = field.scroll,
            )
        }
    }
}

/** The text of a [field] that scrolls itself, each side faded only while text is hidden past it. */
@Composable
private fun FadingSides(
    field: FieldScroll,
    input: @Composable () -> Unit,
) {
    val thickness = with(LocalDensity.current) { CURSOR_THICKNESS.toPx() }
    Box(
        Modifier
            .onSizeChanged { field.width = it.width }
            .sidewaysFade(field.scroll, ControlTokens.labelFade) { field.cursor(thickness) },
        propagateMinConstraints = true,
    ) { input() }
}
