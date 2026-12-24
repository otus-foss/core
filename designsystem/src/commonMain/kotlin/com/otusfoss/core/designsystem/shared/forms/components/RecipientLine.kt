package com.otusfoss.core.designsystem.shared.forms.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.forms.elements.FormRow
import com.otusfoss.core.designsystem.shared.forms.elements.FormRowStyle
import com.otusfoss.core.designsystem.shared.input.elements.EditedText
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import com.otusfoss.core.designsystem.shared.people.components.RecipientChip
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.people.PersonPillTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A [FormRow] of people, such as To: a chip for each of [recipients], wrapping as needed, and the
 * [input] field for the next address. Tapping a chip runs [onChipClick] with its index. With a
 * [problem], such as "Finish this address to send", the text in the field shows as a red chip with
 * the problem below it. [focus] moves the cursor to that field.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun RecipientLine(
    label: String,
    recipients: List<Recipient>,
    input: AddressInput,
    onChipClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    problem: String? = null,
    style: FormRowStyle = FormRowStyle.Compact,
    focus: FocusRequester = remember { FocusRequester() },
) {
    // Centers a single row of chips in the line, beside the label.
    val inset = (style.minHeight - PersonPillTokens.recipientHeight) / 2
    FormRow(label, modifier, style, topAligned = true) {
        Column(Modifier.weight(1f).padding(vertical = inset)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(FormTokens.recipientGap),
                verticalArrangement = Arrangement.spacedBy(FormTokens.recipientGap),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                recipients.forEachIndexed { index, recipient -> RecipientChip(recipient, { onChipClick(index) }) }
                AddressField(label, input, problem, Modifier.weight(1f).focusRequester(focus))
            }
            LineProblem(problem, Modifier.padding(top = inset))
        }
    }
}

/** The [problem] of a line, which unfolds below its chips and folds away with its last words. */
@Composable
private fun LineProblem(
    problem: String?,
    modifier: Modifier,
) {
    var shown by remember { mutableStateOf(problem.orEmpty()) }
    if (problem != null) shown = problem
    Collapsible(problem != null) {
        // The field already reads the problem out.
        Text(
            shown,
            modifier.clearAndSetSemantics {},
            style = panelTextStyle(),
            color = problemColor,
            fontSize = TypeScale.label,
        )
    }
}

/** The palette has no status colors, so a problem takes the Red folder shade of the theme. */
private val problemColor: Color
    @Composable get() = FolderColor.Red.tint ?: OtusColors.text1

@Composable
private fun AddressField(
    label: String,
    input: AddressInput,
    problem: String?,
    modifier: Modifier,
) {
    val text = input.text
    // Text the caller puts there, such as a chip taken back, is there to go on typing.
    val edited = remember { EditedText(text, atEnd = true) }
    var focused by remember { mutableStateOf(false) }
    BasicTextField(
        value = edited.shown(text),
        onValueChange = { edited.type(it, input.onTextChange) },
        modifier =
            modifier
                .widthIn(min = FormTokens.minAddressWidth)
                .heightIn(min = PersonPillTokens.recipientHeight)
                .semantics {
                    contentDescription = label
                    if (problem != null) error(problem)
                }.onFocusChanged {
                    // A field that just appeared reports no focus either, and has nothing to commit.
                    if (focused && !it.isFocused) input.onCommit()
                    focused = it.isFocused
                }.onPreviewKeyEvent { event ->
                    val backspace = event.key == Key.Backspace && event.type == KeyEventType.KeyDown
                    val removesLast = backspace && text.isEmpty()
                    if (removesLast) input.onRemoveLast()
                    removesLast
                },
        singleLine = true,
        textStyle = if (problem == null) panelTextStyle() else panelTextStyle().copy(color = problemColor),
        cursorBrush = SolidColor(OtusColors.accentLight),
        keyboardOptions =
            KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        keyboardActions =
            KeyboardActions(
                onNext = { if (text.isBlank()) defaultKeyboardAction(ImeAction.Next) else input.onCommit() },
            ),
        decorationBox = { field -> AddressBox(problem != null, field) },
    )
}

/** The [field] as it is, or [unfinished], as a chip like those beside it with a mark in the avatar's place. */
@Composable
private fun AddressBox(
    unfinished: Boolean,
    field: @Composable () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            if (unfinished) Modifier.unfinishedChip() else Modifier,
            horizontalArrangement = Arrangement.spacedBy(PersonPillTokens.recipientGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (unfinished) {
                CompositionLocalProvider(LocalContentColor provides problemColor) {
                    Symbol(Res.drawable.symbol_error, size = PersonPillTokens.problemIconSize)
                }
            }
            field()
        }
    }
}

@Composable
private fun Modifier.unfinishedChip(): Modifier =
    // As wide as the address, not the room the field has.
    width(IntrinsicSize.Max)
        .heightIn(min = PersonPillTokens.recipientHeight)
        .controlSurface(CircleShape)
        .padding(start = PersonPillTokens.problemStart, end = PersonPillTokens.recipientEnd)
