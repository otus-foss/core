package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class HoldMenuTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun show(vararg labels: String) {
        val actions = labels.map { label -> UiAction(label) { calls += label } }
        compose.setContent {
            HoldMenu(actions) { onHold ->
                Box(Modifier.size(200.dp).combinedClickable(onLongClick = onHold, onClick = { calls += "tap" })) {
                    Text("Row")
                }
            }
        }
    }

    private fun hold() = compose.onNodeWithText("Row").performTouchInput { longClick() }

    @Test
    fun holdingOpensTheActionsAndPickingOneRunsItAndCloses() {
        show("Edit", "Delete")
        hold()
        compose.onNodeWithText("Delete").performClick()

        compose.onNodeWithText("Edit").assertDoesNotExist()
        assertEquals(listOf("Delete"), calls)
    }

    @Test
    fun aTapStaysATap() {
        show("Edit")
        compose.onNodeWithText("Row").performClick()

        compose.onNodeWithText("Edit").assertDoesNotExist()
        assertEquals(listOf("tap"), calls)
    }

    @Test
    fun withoutActionsAHoldDoesNotOpenAnEmptyMenu() {
        show()
        hold()

        // The row does not know of a long press, so it takes the hold as a slow tap.
        assertEquals(listOf("tap"), calls)
    }
}
