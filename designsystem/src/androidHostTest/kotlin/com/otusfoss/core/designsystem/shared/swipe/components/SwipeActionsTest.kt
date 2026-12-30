package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.rows.SwipeTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A row the list keeps, whose Archive is gone once it has run. */
@RunWith(RobolectricTestRunner::class)
class SwipeActionsTest {
    @get:Rule
    val compose = createComposeRule()

    private var archived by mutableStateOf(false)
    private var deletes by mutableIntStateOf(0)

    @Test
    fun anActionThatTakesItselfAwayLeavesTheRowAtRest() {
        show(changes = true)

        swipe { swipeRight() }

        assertEquals(true, archived)
        compose.onNodeWithTag(ROW).assertLeftPositionInRootIsEqualTo(0.dp)
    }

    @Test
    fun aRowWhoseDataStaysReturnsAfterTheWait() {
        show(changes = false)

        swipe { swipeRight() }
        compose.mainClock.advanceTimeBy(SwipeTokens.DISMISS_RESTORE_MILLIS)
        compose.waitForIdle()

        compose.onNodeWithTag(ROW).assertLeftPositionInRootIsEqualTo(0.dp)
    }

    @Test
    fun theOtherSideWorksOnceTheRowIsBack() {
        show(changes = true)
        swipe { swipeRight() }

        swipe { swipeLeft() }

        assertEquals(1, deletes)
    }

    private fun swipe(gesture: TouchInjectionScope.() -> Unit) {
        compose.onNodeWithTag(ROW).performTouchInput(gesture)
        compose.waitForIdle()
    }

    /** A row offering Archive until it is archived; its data then [changes] or not. */
    private fun show(changes: Boolean) =
        compose.setContent {
            SwipeActions(
                startToEnd = SwipeAction(archive, dismisses = true).takeUnless { archived },
                endToStart = SwipeAction(delete),
                settledBy = archived.takeIf { changes },
            ) {
                Box(Modifier.fillMaxWidth().height(64.dp).testTag(ROW))
            }
        }

    private val archive = UiAction("Archive", Res.drawable.symbol_archive) { archived = true }
    private val delete = UiAction("Delete", Res.drawable.symbol_delete) { deletes++ }

    private companion object {
        const val ROW = "row"
    }
}
