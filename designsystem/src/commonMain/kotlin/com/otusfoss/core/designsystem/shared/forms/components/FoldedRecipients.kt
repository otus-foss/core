package com.otusfoss.core.designsystem.shared.forms.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.forms.elements.FormRow
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Everyone a message goes to on one line, in the place of its [RecipientLine]s: the [people], such as
 * "Grace, Ada and 3 others", and [hidden] after them, such as "1 in Bcc", for those the names leave
 * out. Tapping it runs [onUnfold], which shows the lines.
 */
@Composable
public fun FoldedRecipients(
    label: String,
    people: String,
    onUnfold: () -> Unit,
    modifier: Modifier = Modifier,
    hidden: String? = null,
) {
    val spoken = listOfNotNull("$label $people", hidden).joinToString()
    FormRow(
        label,
        modifier
            .clickable(onClickLabel = "Show everyone", role = Role.Button, onClick = onUnfold)
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        FadingText(people, Modifier.weight(1f))
        if (hidden != null) {
            Text(hidden, style = panelTextStyle(), color = OtusColors.text2, fontSize = TypeScale.label, maxLines = 1)
        }
        Box(Modifier.padding(end = Spacing.iconGap)) {
            Symbol(Res.drawable.symbol_expand_more, size = FormTokens.unfoldIconSize)
        }
    }
}
