package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.rows.components.SummaryCard
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import com.otusfoss.core.designsystem.shared.selection.components.PickerSearch
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun sheetFrame() =
        compose.screenScreenshot("sheet_frame") {
            SheetFrame("Move to", onDismiss = {}) {
                SummaryCard("Invoice 2026-031", "Tomas Berg", Modifier.padding(16.dp))
            }
        }

    @Test
    fun selectionSheet() =
        compose.screenScreenshot("selection_sheet_search") {
            ListSheet(
                "From",
                {},
                done = UiAction("Done", onClick = {}),
                onClear = {},
                search = { PickerSearch("", {}, "Search people") },
                scrolls = true,
            ) {
                listOf(DemoPeople.mira, DemoPeople.tomas, DemoPeople.lena).forEachIndexed { index, person ->
                    val address = "${person.name.substringBefore(' ').lowercase()}@example.com"
                    PickRow(person.name, address, PickMark(index == 0, multiple = true), {}) {
                        PersonAvatar(person.avatar, EntryTokens.avatarSize)
                    }
                }
            }
        }

    @Test
    fun selectionSheetApplyDisabled() =
        compose.screenScreenshot("selection_sheet_apply_disabled") {
            ListSheet(
                "Folder",
                {},
                done = UiAction("Done", enabled = false, onClick = {}),
                onClear = {},
                scrolls = true,
            ) {
                PickRow("Receipts", null, PickMark(false, multiple = true), {})
            }
        }
}
