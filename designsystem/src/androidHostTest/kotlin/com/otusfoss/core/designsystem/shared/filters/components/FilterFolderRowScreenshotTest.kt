package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.mail.folders.components.FilterFolderRow
import com.otusfoss.core.designsystem.mail.folders.components.FolderCheck
import com.otusfoss.core.designsystem.mail.folders.components.FolderExpansion
import com.otusfoss.core.designsystem.mail.folders.components.TreeFolder
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.Chip
import com.otusfoss.core.designsystem.shared.folders.elements.FolderGlyph
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class FilterFolderRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun folderRows() =
        compose.screenshot("filter_folder_rows") {
            Column {
                FilterFolderRow(
                    TreeFolder("Clients"),
                    FolderCheck.On,
                    {},
                    expansion = FolderExpansion(expanded = true) {},
                    subrow = { Chip("Only this folder", {}) },
                ) { FolderGlyph(FolderColor.Blue, size = ControlTokens.chipIconSize) }
                FilterFolderRow(
                    TreeFolder("Acme", depth = 1),
                    FolderCheck.Included,
                    {},
                ) { FolderGlyph(FolderColor.Default, size = ControlTokens.chipIconSize) }
                FilterFolderRow(
                    TreeFolder("Invoices", path = "Finance"),
                    FolderCheck.Off,
                    {},
                ) { FolderGlyph(FolderColor.Yellow, size = ControlTokens.chipIconSize) }
            }
        }
}
