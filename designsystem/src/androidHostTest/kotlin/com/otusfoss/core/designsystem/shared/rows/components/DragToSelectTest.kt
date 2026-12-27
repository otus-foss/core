package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class DragToSelectTest {
    @get:Rule
    val compose = createComposeRule()

    private var ids by mutableStateOf(listOf("A", "B", "C"))
    private var selected by mutableStateOf(emptySet<String>())

    @Test
    fun rowsThatLoadDuringADragJoinIt() {
        show()
        list().performTouchInput { down(row(0)) }
        compose.mainClock.advanceTimeBy(HOLD_MILLIS)
        list().performTouchInput { moveTo(row(2)) }
        compose.runOnIdle { ids = listOf("A", "B", "C", "D", "E") }
        list().performTouchInput { moveTo(row(3)) }
        compose.waitForIdle()
        assertEquals(setOf("A", "B", "C", "D"), selected)
        list().performTouchInput { up() }
    }

    private fun list() = compose.onNodeWithTag(LIST)

    private fun row(index: Int) = with(compose.density) { Offset(100f, (ROW * index + ROW / 2).toPx()) }

    /** Rows whose long press toggles them, as an inbox row's does. */
    private fun show() =
        compose.setContent {
            val state = rememberLazyListState()
            LazyColumn(
                Modifier
                    .fillMaxWidth()
                    .requiredHeight(400.dp)
                    .testTag(LIST)
                    .dragToSelect(state, { ids }, { selected }) { selected = it },
                state = state,
            ) {
                items(ids, key = { it }) { id ->
                    Box(
                        Modifier.fillMaxWidth().height(ROW).pointerInput(id) {
                            detectTapGestures(onLongPress = { selected = selected + id })
                        },
                    )
                }
            }
        }

    private companion object {
        val ROW = 60.dp
        const val LIST = "list"
        const val HOLD_MILLIS = 1_000L
    }
}
