package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ListSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun clearAndFootnote() =
        compose.screenScreenshot("list_sheet_footnote") {
            ListSheet("Show mail from", onDismiss = {}, onClear = {}) {
                PickRow("Every account", null, PickMark(selected = true), {})
                PickRow("Work", "ada@example.com", PickMark(selected = false), {})
                PickRow("Home", "ada@example.org", PickMark(selected = false), {})
                SheetFootnote("Pick an account to see only its mail and folders.")
            }
        }
}
