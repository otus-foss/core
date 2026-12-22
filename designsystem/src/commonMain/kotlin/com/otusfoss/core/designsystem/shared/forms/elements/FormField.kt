package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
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
import com.otusfoss.core.designsystem.shared.controls.elements.sidewaysFade
import com.otusfoss.core.designsystem.shared.input.elements.InputKind
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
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
    val scroll = rememberScrollState()
    FormRow(label, modifier, style, divided) {
        // The field is as wide as its text inside this scroll, which follows the cursor, so each
        // side fades only while text is hidden past it.
        Box(Modifier.weight(1f).sidewaysFade(scroll, ControlTokens.labelFade), propagateMinConstraints = true) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.horizontalScroll(scroll).semantics { contentDescription = label },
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
