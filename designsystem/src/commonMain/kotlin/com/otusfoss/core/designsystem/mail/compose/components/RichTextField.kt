package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import com.otusfoss.core.designsystem.shared.input.elements.FieldLabel
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.editing.ComposeTokens
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * The form field for formatted [text]: its [label] over a box like an `InputField`'s, a few lines
 * tall and growing with what is written. A tap anywhere in the box writes.
 */
@Composable
public fun RichTextField(
    label: String,
    text: RichText,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FormTokens.fieldGap)) {
        FieldLabel(label)
        RichTextBody(
            text,
            placeholder = "",
            Modifier
                .controlSurface(SmoothCornerShape(SheetTokens.rowRadius))
                .heightIn(min = ComposeTokens.textFieldMinHeight)
                .padding(horizontal = FormTokens.fieldInset - PageTokens.textInset),
            label = label,
            inset = ComposeTokens.textFieldInset,
        )
    }
}
