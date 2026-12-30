package com.otusfoss.core.settings.presentation.components

import androidx.compose.runtime.Composable
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingRow
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import com.otusfoss.core.settings.presentation.SettingsItem

/**
 * A search result: its name, [where][SettingsItem.place] it is, and its current value, or a chevron
 * for a page. An unavailable setting or page says what it waits on in place of that, and still opens
 * the page it is on, where that other setting is.
 */
@Composable
internal fun SettingsResultRow(item: SettingsItem) {
    if (item.isPage) {
        SettingPageRow(item.title, item::onOpen, description = item.unavailable ?: item.place, icon = item.icon)
    } else {
        SettingRow(item.title, item::onOpen, description = item.unavailable ?: item.place, icon = item.icon) {
            item.value?.let { ValueButton(it) }
        }
    }
}
