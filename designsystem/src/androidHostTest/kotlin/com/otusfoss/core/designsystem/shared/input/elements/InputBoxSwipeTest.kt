package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** A sideways swipe scrolls a long text, and is the parent's when the text fits. */
@RunWith(RobolectricTestRunner::class)
class InputBoxSwipeTest {
    @get:Rule
    val compose = createComposeRule()

    private var dragged = 0f

    @Test
    fun aTextThatFitsLetsASwipeThrough() {
        swipe("ada")
        assertNotEquals(0f, dragged)
    }

    @Test
    fun anEmptyFieldLetsASwipeThrough() {
        swipe("")
        assertNotEquals(0f, dragged)
    }

    @Test
    fun aPasswordThatFitsLetsASwipeThrough() {
        swipe("secret", InputKind.Password)
        assertNotEquals(0f, dragged)
    }

    @Test
    fun aLongTextKeepsTheSwipeToScrollItself() {
        swipe("ada.lovelace@analytical-engine.example.com/notes")
        assertEquals(0f, dragged)
    }

    private fun swipe(
        value: String,
        kind: InputKind = InputKind.Text,
    ) {
        compose.setContent {
            OtusTheme {
                val parent = rememberDraggableState { dragged += it }
                Box(Modifier.draggable(parent, Orientation.Horizontal)) {
                    InputBox(value, {}, "Field", InputLook(kind = kind), Modifier.width(240.dp))
                }
            }
        }
        compose.onNodeWithContentDescription("Field").performTouchInput { swipeLeft() }
        compose.waitForIdle()
    }
}
