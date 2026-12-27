package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SheetPagesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aPagesDoneRunsWithWhatWasTypedOnIt() {
        var saved: String? = null
        compose.setContent {
            var open by remember { mutableStateOf(false) }
            SheetFrame("Rule", {}) {
                Text("Open", Modifier.clickable { open = true })
                if (open) {
                    var text by remember { mutableStateOf("") }
                    // Read while composing, as a sheet does that builds its value from the fields.
                    val typed = text
                    SheetFrame(
                        "Add condition",
                        { open = false },
                        done =
                            UiAction("Add", enabled = typed.isNotEmpty()) { saved = typed },
                    ) {
                        InputField("Text", text, { text = it })
                    }
                }
            }
        }
        compose.onNodeWithText("Open").performClick()
        compose.waitForIdle()
        compose.onNode(hasSetTextAction()).performTextInput("test")
        compose.onNodeWithText("Add").performClick()
        compose.waitForIdle()
        assertEquals("test", saved)
    }

    @Test
    fun aPagesBackArrowReturnsToItsSheet() {
        compose.setContent {
            var open by remember { mutableStateOf(false) }
            SheetFrame("Templates", {}) {
                Text("Open", Modifier.clickable { open = true })
                if (open) SheetFrame("Template", { open = false }) { Text("Body") }
            }
        }
        compose.onNodeWithContentDescription("Back").assertDoesNotExist()
        compose.onNodeWithText("Open").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Body").assertDoesNotExist()
        compose.onNodeWithText("Open").assertIsDisplayed()
    }

    @Test
    fun anInputSheetOpenedFromASheetHasItsFieldFocused() {
        compose.setContent {
            var open by remember { mutableStateOf(false) }
            SheetFrame("Templates", {}) {
                Text("Open", Modifier.clickable { open = true })
                if (open) InputSheet("Save template", "Name", "Save", onConfirm = {}, onDismiss = { open = false })
            }
        }
        compose.onNodeWithText("Open").performClick()
        compose.waitForIdle()
        compose.onNode(hasSetTextAction()).assertIsFocused()
    }

    @Test
    fun aSheetThatIsSlidingAwayTakesNoSecondAction() {
        var deleting = false
        var saved = false
        compose.setContent {
            SheetFrame(
                "Rule",
                {},
                done = UiAction("Save") { saved = true },
                leadingAction = { SheetHeaderAction("Delete", { deleting = true }) },
            ) { Text("Body") }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Save").performClick()
        compose.mainClock.advanceTimeBy(CLOSING_MILLIS)
        compose.onNodeWithText("Delete").performClick()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(true to false, saved to deleting)
    }

    @Test
    fun aShorterPageShrinksTheSheet() {
        compose.setContent {
            var open by remember { mutableStateOf(false) }
            SheetFrame("Templates", {}) {
                Text("Open", Modifier.height(320.dp).clickable { open = true })
                if (open) SheetFrame("Save template", { open = false }) { Text("Name") }
            }
        }
        val list = sheetHeight()
        compose.onNodeWithText("Open").performClick()
        compose.waitForIdle()
        assertTrue(sheetHeight() < list - 200.dp)
    }

    private fun sheetHeight() =
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)).getUnclippedBoundsInRoot().height

    @Test
    fun theTextSavedIsTheOneThatWasAccepted() {
        var saved: String? = null
        compose.setContent {
            InputSheet(
                "Rename calendar",
                "Name",
                "Rename",
                onConfirm = { saved = it },
                onDismiss = {},
                initial = "Work",
            )
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Rename").performClick()
        compose.mainClock.advanceTimeBy(CLOSING_MILLIS)
        compose.onNode(hasSetTextAction()).performTextClearance()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals("Work", saved)
    }

    @Test
    fun aKeyboardsFocusAndThePaneTitleFollowTheOpenPage() {
        var opened = 0
        lateinit var input: InputModeManager
        val trigger = FocusRequester()
        compose.setContent {
            var open by remember { mutableStateOf(false) }
            SheetFrame("New folder", {}) {
                input = LocalInputModeManager.current
                Text(
                    "Choose color",
                    Modifier.focusRequester(trigger).clickable {
                        opened++
                        open = true
                    },
                )
                if (open) SheetFrame("Color", { open = false }) { Text("Teal") }
            }
        }
        compose.runOnIdle {
            input.requestInputMode(InputMode.Keyboard)
            trigger.requestFocus()
        }
        compose.onNodeWithText("Choose color").performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        assertEquals("Color", paneTitle())
        compose.onNodeWithContentDescription("Back").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()
        assertEquals("New folder", paneTitle())
        compose.onNodeWithText("Choose color").assertIsFocused()
        assertEquals(1, opened)
    }

    @Test
    fun aClosedPageFadesOutFromItsLastFrame() {
        val pages = SheetPages()
        var open by mutableStateOf(true)
        compose.setContent {
            Column {
                SheetPagesHost(pages, remember { HeldHeight() }) {
                    Text("Root")
                    if (open) SheetPageOf(pages, "Page", {}, {}) { _, _, _ -> Text("Page body") }
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            open = false
            Snapshot.sendApplyNotifications()
        }
        compose.mainClock.advanceTimeBy(CLOSING_MILLIS)
        compose.onNodeWithText("Page body").assertDoesNotExist()
        assertEquals(1, pages.leaving.size)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(0, pages.leaving.size)
    }

    private fun paneTitle() =
        compose
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))
            .fetchSemanticsNode()
            .config[SemanticsProperties.PaneTitle]

    private companion object {
        /** Into the sheet's slide away, which has not ended yet. */
        const val CLOSING_MILLIS = 64L
    }
}
