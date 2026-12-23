package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role

/** Screen readers hear the whole control as one button named [description], not its parts. */
internal fun Modifier.spokenAsButton(
    description: String,
    onClick: () -> Unit,
): Modifier =
    clearAndSetSemantics {
        contentDescription = description
        role = Role.Button
        onClick {
            onClick()
            true
        }
    }
