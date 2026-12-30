package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
    fun aClosingPageStaysUntilItHasFadedOut() {
        var closed = false
        var done = false
        compose.setContent {
            var open by remember { mutableStateOf(false) }
            SheetFrame("Templates", {}, done = null) {
                Text("Open", Modifier.clickable { open = true })
                if (open) {
                    SheetFrame(
                        "Template",
                        {
                            closed = true
                            open = false
                        },
                        done = UiAction("Use") { done = true },
                    ) { Text("Body") }
                }
            }
        }
        compose.onNodeWithText("Open").performClick()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription("Back").performClick()
        compose.mainClock.advanceTimeBy(CLOSING_MILLIS)
        compose.onNodeWithText("Body").assertIsDisplayed()
        compose.onNodeWithText("Open").assertIsDisplayed()
        assertEquals(false, closed)
        compose.onNodeWithText("Use").performClick()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Body").assertDoesNotExist()
        assertEquals(true to false, closed to done)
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

    private companion object {
        /** Into a slide or a fade away, which has not ended yet. */
        const val CLOSING_MILLIS = 64L
    }
}
