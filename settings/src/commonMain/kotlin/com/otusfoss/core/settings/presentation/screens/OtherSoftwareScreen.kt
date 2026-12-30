package com.otusfoss.core.settings.presentation.screens

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.otusfoss.core.designsystem.shared.pages.components.ListSubpage
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow
import com.otusfoss.core.settings.domain.Software
import com.otusfoss.core.settings.presentation.components.loaded

/** The page's title, which the row that opens it and the app's settings search also show. */
public const val OTHER_SOFTWARE_TITLE: String = "Other software"

/**
 * The software and data of others inside the app, each with its license. [read] gives them, through
 * [readSoftware][com.otusfoss.core.settings.data.readSoftware] from the list the app carries.
 * [onOpen] gets the name of the tapped one, which [SoftwareLicenseScreen] shows.
 */
@Composable
public fun OtherSoftwareScreen(
    read: suspend () -> List<Software>,
    onOpen: (name: String) -> Unit,
    onBack: () -> Unit,
) {
    val software by loaded(load = read)
    ListSubpage(
        OTHER_SOFTWARE_TITLE,
        onBack,
        software?.let {
            { items(it) { entry -> SettingPageRow(entry.name, { onOpen(entry.name) }, description = entry.license) } }
        },
    )
}
