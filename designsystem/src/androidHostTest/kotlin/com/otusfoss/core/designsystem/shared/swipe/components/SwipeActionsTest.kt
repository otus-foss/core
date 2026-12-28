package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.test.assertTrue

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

    @Test
    fun anAcceptedSwipeRunsAlsoWhenItsRowLeavesDuringTheSlide() {
        var listed by mutableStateOf(true)
        compose.setContent { if (listed) Row(ROW) }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag(ROW).performTouchInput { swipeRight() }
        compose.mainClock.advanceTimeByFrame()

        listed = false
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertEquals(true, archived)
    }

    @Test
    fun oneReleaseAtATimeRunsInAGroup() {
        val group = SwipeGroup()
        compose.setContent {
            Column {
                Row(ROW, group)
                Row(OTHER, group, changes = false)
            }
        }
        // The second row follows the first, so it is touched where it lies, not where its content went.
        val other = compose.onNodeWithTag(OTHER).fetchSemanticsNode().boundsInRoot
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag(ROW).performTouchInput { swipeRight() }
        compose.mainClock.advanceTimeByFrame()

        compose.onRoot().performTouchInput {
            swipe(Offset(other.right - 1f, other.center.y), Offset(other.left + 1f, other.center.y))
        }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertEquals(true, archived)
        assertEquals(0, deletes)
    }

    @Test
    fun aRightToLeftRowFollowsTheFinger() {
        compose.setContent { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Row(ROW) } }
        val rest = compose.onNodeWithTag(ROW).getUnclippedBoundsInRoot().left

        compose.onNodeWithTag(ROW).performTouchInput {
            down(center)
            moveBy(Offset(-width / 4f, 0f))
        }

        assertTrue(compose.onNodeWithTag(ROW).getUnclippedBoundsInRoot().left < rest)
    }

    private fun swipe(gesture: TouchInjectionScope.() -> Unit) {
        compose.onNodeWithTag(ROW).performTouchInput(gesture)
        compose.waitForIdle()
    }

    /** A row offering Archive until it is archived; its data then [changes] or not. */
    private fun show(changes: Boolean) = compose.setContent { Row(ROW, changes = changes) }

    @Composable
    private fun Row(
        tag: String,
        group: SwipeGroup? = null,
        changes: Boolean = true,
    ) {
        SwipeActions(
            startToEnd = SwipeAction(archive, dismisses = true).takeUnless { archived },
            endToStart = SwipeAction(delete),
            settledBy = archived.takeIf { changes },
            group = group,
        ) {
            Box(Modifier.fillMaxWidth().height(64.dp).testTag(tag))
        }
    }

    private val archive = UiAction("Archive", Res.drawable.symbol_archive) { archived = true }
    private val delete = UiAction("Delete", Res.drawable.symbol_delete) { deletes++ }

    private companion object {
        const val ROW = "row"
        const val OTHER = "other"
    }
}
