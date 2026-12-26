package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_close
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The small `text2` label above a form field, such as "First name", the same gap above every
 * field. An [action] at its end, such as an info button, overhangs the line instead of making it
 * taller, so a label with one sits as close to its field as one without.
 */
@Composable
public fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = FormTokens.fieldLabelHeight).padding(horizontal = FormTokens.fieldInset),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            Modifier.weight(1f),
            style = panelTextStyle(),
            fontSize = TypeScale.label,
            color = OtusColors.text2,
        )
        if (action != null) Box(Modifier.overhang()) { action() }
    }
}

/** A [FieldLabel] over [fields] that belong together, such as every address. */
@Composable
public fun FieldGroup(
    label: String,
    action: (@Composable () -> Unit)? = null,
    fields: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(FormTokens.fieldGap)) {
        FieldLabel(label, action = action)
        Column(verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap)) { fields() }
    }
}

/** Measures the content at its own height but takes none, centering it on the line instead. */
private fun Modifier.overhang(): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        layout(placeable.width, 0) { placeable.place(0, -placeable.height / 2) }
    }

/** The ✕ inside a form field that removes the field, read to screen readers as [description]. */
@Composable
internal fun RemoveFieldButton(
    description: String,
    onRemove: () -> Unit,
) {
    IconButton(description, onRemove, look = IconButtonLook.Bare) {
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) { Symbol(Res.drawable.symbol_close) }
    }
}
