package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class DialogScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun confirmDialog() =
        compose.screenScreenshot("confirm_dialog") {
            ConfirmDialog(
                "Remove account?",
                "Mail stored on this phone for ada@example.com is removed. The server keeps it.",
                "Remove",
                {},
                {},
            )
        }

    @Test
    fun confirmDialogLight() =
        compose.screenScreenshot("confirm_dialog_light", palette = ThemeChoice(ThemeBase.Light).palette) { Discard() }

    @Test
    fun confirmDialogLargestText() =
        compose.screenScreenshot("confirm_dialog_largest_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Discard()
            }
        }

    @Composable
    private fun Discard() = ConfirmDialog("Discard this event?", null, "Discard", {}, {}, "Keep editing")

    @Test
    fun confirmRunsAfterClosing() {
        val calls = mutableListOf<String>()
        compose.setContent {
            ConfirmDialog(
                "Delete folder?",
                "Its messages move to Trash.",
                "Delete",
                onConfirm = { calls += "confirm" },
                onDismiss = { calls += "dismiss" },
            )
        }
        compose.onNode(isDialog()).assertExists()
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("dismiss", "confirm"), calls)
    }

    @Test
    fun anAlternativeRunsAfterClosingAndTheScrimOnlyCloses() {
        val calls = mutableListOf<String>()
        compose.setContent {
            ConfirmDialog(
                "Send without an attachment?",
                null,
                "Attach file",
                onConfirm = { calls += "confirm" },
                onDismiss = { calls += "dismiss" },
                alternative = UiAction("Send anyway") { calls += "alternative" },
            )
        }
        compose.onNodeWithText("Cancel").assertDoesNotExist()
        compose.onNodeWithText("Send anyway").performClick()
        assertEquals(listOf("dismiss", "alternative"), calls)
        calls.clear()
        compose.onNodeWithContentDescription("Dismiss Send without an attachment?").performTouchInput {
            click(topCenter + Offset(0f, 1f))
        }
        assertEquals(listOf("dismiss"), calls)
    }
}
