package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.shared.overlays.components.InputSheet
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** Where typing goes in a field that already holds text. */
@RunWith(RobolectricTestRunner::class)
class InputFieldTypingTest {
    @get:Rule
    val compose = createComposeRule()

    private var text by mutableStateOf("Gallery")

    @Test
    fun aSheetForANameThatExistsGoesOnAtItsEnd() {
        compose.setContent {
            OtusTheme {
                WithBackDispatcher {
                    InputSheet("Rename", "Name", "Save", {}, {}, "Gallery", {
                        text = it
                        null
                    })
                }
            }
        }
        type(" walls")
        assertEquals("Gallery walls", text)
    }

    @Test
    fun aTapMovesTheCursor() {
        show()
        field().performTouchInput { click(Offset(1f, centerY)) }
        type("The ")
        assertEquals("The Gallery", text)
    }

    @Test
    fun typingGoesOnAfterTextTheOwnerFillsInLater() {
        text = ""
        show()
        compose.runOnIdle { text = "Gallery" }
        type(" walls")
        assertEquals("Gallery walls", text)
    }

    @Test
    fun theSameTextCanBeTypedAgainAfterTheOwnerClearedIt() {
        text = ""
        show()
        type("a")
        compose.runOnIdle { text = "" }
        type("a")
        assertEquals("a", text)
    }

    private fun show() = compose.setContent { OtusTheme { InputField("Name", text, { text = it }) } }

    private fun field() = compose.onNode(hasSetTextAction())

    private fun type(text: String) {
        field().performTextInput(text)
        compose.waitForIdle()
    }
}
