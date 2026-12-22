package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.otusfoss.core.designsystem.shared.input.elements.FadingField
import com.otusfoss.core.designsystem.shared.input.elements.InputKind
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A [FormRow] with a borderless single-line field, such as a subject or a title. [kind] picks the
 * keyboard; text fields also capitalize sentences. [placeholder] shows in `text3` while it is
 * empty. [imeAction] is the keyboard's action key: the last field of a form passes `Done`.
 */
@Composable
public fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    kind: InputKind = InputKind.Text,
    placeholder: String? = null,
    style: FormRowStyle = FormRowStyle.Compact,
    divided: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
) {
    val textStyle = panelTextStyle()
    val text = kind == InputKind.Text
    FormRow(label, modifier, style, divided) {
        FadingField(Modifier.weight(1f)) { scrolling ->
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = scrolling.semantics { contentDescription = label },
                singleLine = true,
                textStyle = textStyle,
                cursorBrush = SolidColor(OtusColors.accentLight),
                keyboardOptions =
                    KeyboardOptions(
                        capitalization = if (text) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
                        autoCorrectEnabled = text,
                        keyboardType = kind.keyboardType,
                        imeAction = imeAction,
                    ),
                decorationBox = { field ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(placeholder, style = textStyle, color = OtusColors.text3)
                        }
                        field()
                    }
                },
            )
        }
    }
}
