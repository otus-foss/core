package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class InputSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun initialValue() = compose.screenScreenshot("input_sheet") { Sheet() }

    // An edited name that is taken shows why and disables Save.
    @Test
    fun problem() =
        compose.screenScreenshot(
            "input_sheet_problem",
            { onNode(hasSetTextAction()).performTextReplacement("Inbox") },
        ) {
            Sheet()
        }

    // Without a confirm icon the action is text, and a save that fails keeps the sheet with why.
    @Test
    fun saveFailed() =
        compose.screenScreenshot(
            "input_sheet_failed",
            { onNodeWithText("Save").performClick() },
        ) {
            InputSheet(
                "Save template",
                "Name",
                "Save",
                onConfirm = {},
                onDismiss = {},
                initial = "Opening hours",
                confirmIcon = null,
                beforeConfirm = { "Couldn't save the template." },
            )
        }

    @Composable
    private fun Sheet() =
        InputSheet(
            "Rename folder",
            "Name",
            "Save",
            onConfirm = {},
            onDismiss = {},
            initial = "Receipts",
            problem = { if (it == "Inbox") "A folder named Inbox already exists." else null },
        )
}
