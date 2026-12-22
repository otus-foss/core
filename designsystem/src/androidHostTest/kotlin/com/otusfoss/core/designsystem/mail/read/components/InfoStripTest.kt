package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.InfoStrip
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class InfoStripTest {
    @get:Rule
    val compose = createComposeRule()

    private var opened = 0
    private var copied = 0
    private var framed by mutableStateOf(true)
    private var subtitle by mutableStateOf("Tomorrow")

    private val title = "482 913"
    private val open = UiAction("Show the date") { opened++ }
    private val copy = UiAction("Copy", Res.drawable.symbol_content_copy) { copied++ }

    @Test
    fun aTapOnTheTextRunsOnlyOpen() {
        show()
        compose.onNodeWithText(title, useUnmergedTree = true).performClick()
        assertTaps(opened = 1, copied = 0)
    }

    @Test
    fun theWholeStripOutsideTheButtonReacts() {
        show()
        val button = compose.onNodeWithText(copy.label).fetchSemanticsNode().boundsInRoot
        tapStrip { Offset(20f, centerY) }
        tapStrip { Offset(width / 3f, 2f) }
        tapStrip { Offset(width / 3f, height - 3f) }
        compose.onRoot().performTouchInput { click(Offset(button.center.x, button.top - 2f)) }
        assertTaps(opened = 4, copied = 0)
    }

    @Test
    fun aTapOnTheButtonRunsOnlyTheButton() {
        show()
        compose.onNodeWithText(copy.label).performClick()
        assertTaps(opened = 0, copied = 1)
    }

    @Test
    fun screenReadersHearTheLabelAndTheStripNeverShowsIt() {
        show()
        val strip = compose.onNode(hasText(title) and hasClickAction()).fetchSemanticsNode()
        assertEquals(open.label, strip.config[SemanticsActions.OnClick].label)
        compose.onNodeWithText(open.label).assertDoesNotExist()
        compose.onNode(hasText(title) and hasText(copy.label)).assertDoesNotExist()
    }

    @Test
    fun aStripWithoutOpenOnlyHasItsButton() {
        show(open = null)
        compose.onAllNodes(hasClickAction()).assertCountEquals(1)
    }

    @Test
    fun aStripTakesNoTapsFromTheMomentItLosesItsFrame() {
        show()
        val text = compose.onNodeWithText(title, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        compose.mainClock.autoAdvance = false
        framed = false
        compose.mainClock.advanceTimeByFrame()
        compose.onRoot().performTouchInput { click(text.center) }
        compose.mainClock.autoAdvance = true
        compose.onAllNodes(hasClickAction()).assertCountEquals(1)
        assertTaps(opened = 0, copied = 0)
    }

    @Test
    fun aNewSubtitleMovesNothing() {
        show()
        val before = places()
        subtitle = "Today"
        compose.waitForIdle()
        assertEquals(before, places())
    }

    private fun show(open: UiAction? = this.open) =
        compose.setContent {
            OtusTheme {
                // The theme's surface stretches its child, so the strip sits in a box that does not.
                Box { InfoStrip(Res.drawable.symbol_key, title, subtitle, copy, framed = framed, open = open) }
            }
        }

    private fun tapStrip(at: TouchInjectionScope.() -> Offset) {
        compose.onNode(hasText(title) and hasClickAction()).performTouchInput { click(at()) }
    }

    private fun places() =
        listOf(title, copy.label).map {
            compose.onNodeWithText(it, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        }

    private fun assertTaps(
        opened: Int,
        copied: Int,
    ) = assertEquals(opened to copied, this.opened to this.copied)
}
