package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SuggestedFolderRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** A short suggestion, and one whose person and folder both have to shorten to share the line. */
    @Test
    fun shortAndLong() =
        compose.screenshot("suggested_folder_row") {
            Column(Modifier.width(320.dp)) {
                SuggestedFolderRow(
                    Recipient("Mira Chen", DemoPeople.mira.avatar, "mira@example.org"),
                    FolderName(listOf("Finance", "Invoices"), FolderColor.Yellow, system = false),
                    "Move to Invoices, where Mira's mail usually goes",
                    {},
                )
                SuggestedFolderRow(
                    Recipient("Margaret Hamilton-Knuth", DemoPeople.margaret, "margaret@example.org"),
                    FolderName(listOf("Projects", "Analytical Engine Restoration"), FolderColor.Green, system = false),
                    "Move to Analytical Engine Restoration",
                    {},
                )
            }
        }
}
