package com.otusfoss.core.settings.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.pages.components.PageScaffold
import com.otusfoss.core.designsystem.shared.pages.elements.EmptyNote
import com.otusfoss.core.designsystem.shared.panels.components.PageSearch
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow
import com.otusfoss.core.designsystem.shared.settings.components.settingGroupGap
import com.otusfoss.core.settings.presentation.SettingsItem
import com.otusfoss.core.settings.presentation.components.SettingsResultRow
import com.otusfoss.core.settings.presentation.search

/**
 * The settings home: one row per top-level page of [index]. A search turns the list into every
 * page and setting that matches, best first, each with where it is.
 */
@Composable
public fun SettingsScreen(
    index: List<SettingsItem>,
    onOpenNavigation: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    PageScaffold(
        "Settings",
        navigationLabel = "Open navigation",
        onNavigation = onOpenNavigation,
        search = PageSearch(query, { query = it }, "Search settings"),
    ) {
        if (query.isBlank()) {
            Column {
                index.filter { it.isPage && it.page == null }.forEach { HomeRow(it) }
            }
        } else {
            SearchResults(index.search(query))
        }
    }
}

@Composable
private fun HomeRow(page: SettingsItem) {
    val apart = if (page.startsGroup) Modifier.settingGroupGap() else Modifier
    SettingPageRow(page.title, page::onOpen, apart, page.detail, page.icon)
}

@Composable
private fun SearchResults(found: List<SettingsItem>) {
    if (found.isEmpty()) EmptyNote("No matching settings")
    Column { found.forEach { SettingsResultRow(it) } }
}
