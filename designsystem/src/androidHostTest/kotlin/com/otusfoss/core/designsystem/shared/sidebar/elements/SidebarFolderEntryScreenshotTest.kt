package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_folder_shared
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.LocalIconTint
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SidebarFolderEntryScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // An open parent, its selected child, a tinted folder, a closed parent, a shared folder, and a long name.
    @Test
    fun tree() =
        compose.screenshot("sidebar_folder_entry") {
            Column(Modifier.width(280.dp)) {
                SidebarFolderEntry(SidebarFolder("Receipts", count = "4"), selected = false, expanded = true, {}, {})
                SidebarFolderEntry(
                    SidebarFolder("2026", depth = 1, count = "3"),
                    selected = true,
                    expanded = null,
                    {},
                    {},
                )
                CompositionLocalProvider(LocalIconTint provides FolderColor.Green.tint) {
                    SidebarFolderEntry(SidebarFolder("Travel", depth = 1), selected = false, expanded = null, {}, {})
                }
                SidebarFolderEntry(SidebarFolder("Projects"), selected = false, expanded = false, {}, {})
                SidebarFolderEntry(
                    SidebarFolder("Team", icon = Res.drawable.symbol_folder_shared),
                    selected = false,
                    expanded = null,
                    {},
                    {},
                )
                SidebarFolderEntry(
                    SidebarFolder("Correspondence with the analytical engine society", count = "128"),
                    selected = false,
                    expanded = null,
                    {},
                    {},
                )
            }
        }
}
