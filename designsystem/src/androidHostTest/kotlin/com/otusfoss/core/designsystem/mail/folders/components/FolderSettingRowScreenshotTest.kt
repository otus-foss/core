package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_group
import com.otusfoss.core.designsystem.resources.symbol_short_text
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.reorder.components.ReorderableColumn
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarFolder
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * Folder settings rows: an expanded parent with a rule summary, a nested child, a folder without
 * subfolders and a count, and a shared folder with its owner line.
 */
@RunWith(RobolectricTestRunner::class)
class FolderSettingRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun tree() = compose.screenshot("folder_setting_rows") { Rows() }

    @Test
    fun treeLight() =
        compose.screenshot("folder_setting_rows_light", palette = ThemeChoice(ThemeBase.Light).palette) { Rows() }

    @Composable
    private fun Rows() =
        ReorderableColumn(ROWS, key = { it.folder.label }, onMove = {
            _,
            _,
            ->
        }, Modifier.width(344.dp), background = OtusColors.bgDark) { row ->
            FolderSettingRow(row.folder, row.expanded, {}, {}, detail = row.detail)
        }

    private class Row(
        val folder: SidebarFolder,
        val expanded: Boolean?,
        val detail: (@Composable () -> Unit)? = null,
    )

    private companion object {
        val SUBJECT =
            RuleChipLine(
                "Subject",
                RuleChipValue(listOf(RuleSegment("starts with ", RuleSegmentStyle.Dim), RuleSegment("\"[Acme]\""))),
                icon = Res.drawable.symbol_short_text,
            )
        val ROWS =
            listOf(
                Row(SidebarFolder("Finance"), expanded = true, detail = { FolderRuleSummary(SUBJECT, more = "+1") }),
                Row(SidebarFolder("Invoices", depth = 1, count = "12"), expanded = null),
                Row(SidebarFolder("Newsletters", count = "3"), expanded = false),
                Row(
                    SidebarFolder("Team projects", icon = Res.drawable.symbol_group),
                    expanded = null,
                    detail = { FolderOwnerLine(DemoPeople.grace, "Shared by Grace · can read") },
                ),
            )
    }
}
