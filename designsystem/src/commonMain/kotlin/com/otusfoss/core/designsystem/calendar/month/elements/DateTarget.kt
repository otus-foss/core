package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback

/**
 * The tappable place over a drawn day or month, which screen readers name, since the drawing says
 * nothing to them. A press shows where [look] puts it.
 */
@Composable
internal fun DateTarget(
    look: DateTargetLook,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .semantics {
                contentDescription = look.description
                selected = look.selected
                customActions = look.actions
            }.clickable(interactions, indication = null, enabled = look.enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(look.press.controlPressFeedback(interactions, look.shape))
    }
}

/**
 * What a [DateTarget] says and how a press on it looks; [actions] turn the page for screen readers.
 * One that is not [enabled] takes no tap.
 */
internal class DateTargetLook(
    val description: String,
    val selected: Boolean,
    val shape: Shape,
    val press: Modifier = Modifier.fillMaxSize(),
    val actions: List<CustomAccessibilityAction> = emptyList(),
    val enabled: Boolean = true,
)
