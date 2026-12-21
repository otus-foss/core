package com.otusfoss.core.designsystem.shared.filters.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLabel
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class FolderStackChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** One folder with its parent as a prefix, and a stack of folders with a count of the rest. */
    @Test
    fun oneAndMany() =
        compose.screenshot("folder_stack_chip") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FolderStackChip(
                    listOf(StackedFolder(FolderColor.Yellow, Res.drawable.symbol_folder)),
                    ChipLabel("Invoices", prefix = "Freelancing"),
                    "Folder: Freelancing / Invoices",
                    {},
                )
                FolderStackChip(
                    listOf(
                        StackedFolder(FolderColor.Yellow, Res.drawable.symbol_folder),
                        StackedFolder(FolderColor.Pink, Res.drawable.symbol_folder),
                        StackedFolder(null, Res.drawable.symbol_archive),
                        StackedFolder(FolderColor.Green, Res.drawable.symbol_folder),
                    ),
                    ChipLabel("Invoices", prefix = "Freelancing"),
                    "Folders: Invoices and 3 more",
                    {},
                    more = "+3",
                )
            }
        }
}
