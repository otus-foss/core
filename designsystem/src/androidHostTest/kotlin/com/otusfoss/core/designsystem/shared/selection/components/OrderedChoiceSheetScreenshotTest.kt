package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_flag
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.resources.symbol_mark_email_unread
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class OrderedChoiceSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val pills =
        listOf(
            OrderedChoice("unread", "unread", "Unread", Res.drawable.symbol_mark_email_unread, "Filters"),
            OrderedChoice("flagged", "flagged", "Flagged", Res.drawable.symbol_flag, "Filters"),
            OrderedChoice("files", "files", "Attachments", Res.drawable.symbol_attach_file, "Filters"),
            OrderedChoice("receipts", "receipts", "Receipts", Res.drawable.symbol_folder, "Folders"),
            OrderedChoice(
                "amazon",
                "amazon",
                "Receipts / Amazon",
                Res.drawable.symbol_folder,
                "Folders",
                listOf("Receipts", "Amazon"),
            ),
        )

    @Test
    fun shownAndAvailable() =
        compose.screenScreenshot("ordered_choice_sheet") {
            OrderedChoiceSheet("Pills", listOf("unread", "flagged"), pills, { it }, {}, {})
        }

    @Test
    fun full() =
        compose.screenScreenshot("ordered_choice_sheet_full") {
            OrderedChoiceSheet("Quick view", listOf("unread", "flagged"), pills.take(3), { it }, {}, {}, limit = 2)
        }

    @Test
    fun nothingShown() =
        compose.screenScreenshot("ordered_choice_sheet_empty") {
            OrderedChoiceSheet("Pills", emptyList(), pills.take(3), { it }, {}, {})
        }

    @Test
    fun aFullListOffersNothingToAdd() {
        compose.setContent {
            OrderedChoiceSheet("Quick view", listOf("unread", "flagged"), pills.take(3), { it }, {}, {}, limit = 2)
        }
        compose.onNodeWithText("Attachments").assertHasNoClickAction()
        compose.onNodeWithText("Unread").assertHasClickAction()
    }
}
