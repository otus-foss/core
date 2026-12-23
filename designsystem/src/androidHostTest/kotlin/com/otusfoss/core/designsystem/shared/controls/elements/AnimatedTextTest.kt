package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.AnimatedText
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w320dp-h480dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class AnimatedTextTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val label = mutableStateOf("January")
    private val order = mutableStateOf(0)

    @Test
    fun laterLabelsEnterFromBelowAndEarlierLabelsEnterFromAbove() {
        showLabel()
        val restingTop = child("January").fetchSemanticsNode().positionInRoot.y
        compose.mainClock.autoAdvance = false
        replace("February", 1)
        compose.mainClock.advanceTimeBy(64)
        assertTrue(child("February").fetchSemanticsNode().positionInRoot.y > restingTop)
        assertTrue(child("January").fetchSemanticsNode().positionInRoot.y < restingTop)
        compose.onNodeWithTag(TAG).assertTextEquals("February")
        compose.mainClock.advanceTimeBy(400)
        child("January").assertDoesNotExist()
        assertEquals(restingTop, child("February").fetchSemanticsNode().positionInRoot.y, 1f)
        replace("January", 0)
        compose.mainClock.advanceTimeBy(64)
        assertTrue(child("January").fetchSemanticsNode().positionInRoot.y < restingTop)
        assertTrue(child("February").fetchSemanticsNode().positionInRoot.y > restingTop)
        compose.mainClock.advanceTimeBy(400)
        child("February").assertDoesNotExist()
    }

    @Test
    fun interruptedReplacementSettlesOnLatestLabel() {
        showLabel()
        compose.mainClock.autoAdvance = false
        replace("February", 1)
        compose.mainClock.advanceTimeBy(64)
        replace("December", -1)
        compose.mainClock.advanceTimeBy(64)
        replace("January", 0)
        compose.onNodeWithTag(TAG).assertTextEquals("January")
        compose.mainClock.advanceTimeBy(500)
        child("February").assertDoesNotExist()
        child("December").assertDoesNotExist()
        assertEquals(0f, child("January").fetchSemanticsNode().positionInRoot.y, 1f)
    }

    @Test
    fun unchangedTextStaysStillWhenOrderChanges() {
        showLabel()
        val before = child("January").fetchSemanticsNode().positionInRoot
        compose.mainClock.autoAdvance = false
        replace("January", 12)
        compose.mainClock.advanceTimeBy(64)
        assertEquals(before, child("January").fetchSemanticsNode().positionInRoot)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun aLabelAtTheStartStaysThereWhileItsWidthFollows() {
        label.value = "September 2026"
        compose.setContent {
            OtusTheme {
                Box {
                    AnimatedText(label.value, order.value, Modifier.testTag(TAG), textAlign = TextAlign.Start)
                }
            }
        }
        val before = width()
        compose.mainClock.autoAdvance = false
        replace("May 2026", -1)
        compose.mainClock.advanceTimeBy(64)
        assertEquals(0f, child("May 2026").fetchSemanticsNode().positionInRoot.x, 0f)
        val between = width()
        compose.mainClock.advanceTimeBy(400)
        assertTrue("$before, $between, ${width()}", before > between && between > width())
    }

    private fun width(): Int =
        compose
            .onNodeWithTag(TAG)
            .fetchSemanticsNode()
            .size.width

    private fun showLabel() {
        compose.setContent {
            OtusTheme {
                Box {
                    AnimatedText(label.value, order.value, Modifier.width(200.dp).testTag(TAG))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun replace(
        text: String,
        value: Int,
    ) {
        compose.runOnIdle {
            label.value = text
            order.value = value
        }
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
    }

    private fun child(text: String) =
        compose.onNode(hasText(text) and hasAnyAncestor(hasTestTag(TAG)), useUnmergedTree = true)

    private companion object {
        const val TAG = "Animated label"
    }
}
