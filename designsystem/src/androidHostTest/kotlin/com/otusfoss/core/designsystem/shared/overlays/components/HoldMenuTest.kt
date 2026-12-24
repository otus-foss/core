package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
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
            HoldMenu("row", actions) { onHold ->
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

    @Test
    fun theMenuOfAnItemThatLeavesClosesInsteadOfActingOnTheNextOne() =
        anItemLeavesWhileHeld { name, actions ->
            HoldMenu(name, actions) { onHold -> HeldBox(name, onHold) }
        }

    @Test
    fun aLiftedRowThatLeavesLiesDownInsteadOfActingOnTheNextOne() =
        anItemLeavesWhileHeld { name, actions ->
            HeldRow(name, name, actions, onOpen = {}) { onHold -> HeldBox(name, onHold) }
        }

    /** Holds the first [element] of a list without keys, and takes it out of the list. */
    private fun anItemLeavesWhileHeld(element: @Composable (name: String, actions: List<UiAction>) -> Unit) {
        var names by mutableStateOf(listOf("Ada", "Ben"))
        compose.setContent {
            Column {
                names.forEach { name -> element(name, listOf(UiAction("Delete") { calls += name })) }
            }
        }
        compose.onNodeWithText("Ada").performTouchInput { longClick() }
        compose.onNodeWithText("Delete").assertIsDisplayed()

        names = listOf("Ben")

        compose.onNodeWithText("Delete").assertDoesNotExist()
        compose.onNodeWithText("Ben").performTouchInput { longClick() }
        compose.onNodeWithText("Delete").assertIsDisplayed()
        // A lifted row's menu takes no taps until it has stayed in place for a moment.
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("Ben"), calls)
    }

    @Composable
    private fun HeldBox(
        name: String,
        onHold: (() -> Unit)?,
    ) = Box(Modifier.size(200.dp).combinedClickable(onLongClick = onHold, onClick = {})) { Text(name) }
}
