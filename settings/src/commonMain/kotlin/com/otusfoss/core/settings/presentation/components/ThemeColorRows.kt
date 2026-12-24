package com.otusfoss.core.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_palette
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingToggleRow
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.colors.ThemeColor
import com.otusfoss.core.designsystem.theme.colors.get
import com.otusfoss.core.settings.presentation.description
import com.otusfoss.core.settings.presentation.title

/**
 * A switch that unfolds a row for each color of [choice]'s theme while [expanded]; [onEdit] opens one.
 * On a built-in theme it says a change makes a custom theme; on a custom theme it counts the
 * changed colors.
 */
@Composable
internal fun ThemeColorRows(
    choice: ThemeChoice,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    onEdit: (ThemeColor) -> Unit,
) {
    val palette = choice.palette
    val custom = choice.customTheme
    SettingToggleRow(
        "Customize colors",
        expanded,
        onExpand,
        description =
            if (custom == null) {
                "Changes make a custom theme"
            } else {
                "${custom.colors.size} changed from ${custom.base.title}"
            },
        icon = Res.drawable.symbol_palette,
    )
    Collapsible(expanded) {
        Column {
            ThemeColor.entries.forEach { color ->
                SettingPageRow(color.title, { onEdit(color) }, description = color.description, dot = palette[color])
            }
        }
    }
}
