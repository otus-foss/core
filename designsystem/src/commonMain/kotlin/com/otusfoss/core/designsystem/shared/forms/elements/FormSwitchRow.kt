package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.ToggleSwitch
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/** A [FormRow] that turns something on or off, such as All day; the whole row is the switch. */
@Composable
public fun FormSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: FormRowStyle = FormRowStyle.Compact,
    divided: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    FormRow(
        label,
        modifier
            .semantics { contentDescription = label }
            .toggleable(checked, interactions, indication = null, role = Role.Switch, onValueChange = onCheckedChange)
            .controlPressFeedback(interactions, SmoothCornerShape(SettingTokens.valueRadius)),
        // A switch fits beside its label at any text size.
        style.copy(followsTextSize = false),
        divided,
    ) {
        Spacer(Modifier.weight(1f))
        ToggleSwitch(checked, Modifier.padding(end = FormTokens.switchInset))
    }
}
