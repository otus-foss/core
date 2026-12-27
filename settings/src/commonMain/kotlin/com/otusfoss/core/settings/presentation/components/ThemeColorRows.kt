package com.otusfoss.core.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_palette
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingToggleRow
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.colors.ThemeColor
import com.otusfoss.core.designsystem.theme.colors.get
import com.otusfoss.core.settings.presentation.description
import com.otusfoss.core.settings.presentation.example
import com.otusfoss.core.settings.presentation.title

/**
 * A switch that unfolds a row for each color of [choice]'s theme while [expanded]; [onEdit] opens one.
 * It counts the colors that differ from the built-in theme, or says that a change makes a custom one.
 */
@Composable
internal fun ThemeColorRows(
    choice: ThemeChoice,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    onEdit: (ThemeColor) -> Unit,
) {
    val palette = choice.palette
    SettingToggleRow(
        "Customize colors",
        expanded,
        onExpand,
        description =
            if (choice.changedColors == 0) {
                "Changes make a custom theme"
            } else {
                "${choice.changedColors} changed from ${choice.origin.title}"
            },
        icon = Res.drawable.symbol_palette,
    )
    Collapsible(expanded) {
        Column {
            ThemeColor.entries.forEach { color ->
                SettingPageRow(
                    color.title,
                    { onEdit(color) },
                    Modifier.spoken(color.example),
                    description = color.description,
                    dot = palette[color],
                )
            }
        }
    }
}

private fun Modifier.spoken(example: String?): Modifier =
    if (example == null) this else semantics { stateDescription = example }
