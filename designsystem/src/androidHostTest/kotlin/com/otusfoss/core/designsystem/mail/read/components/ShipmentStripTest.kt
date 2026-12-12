package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ShipmentStripTest {
    @get:Rule val compose = createComposeRule()

    private val status = "Out for delivery"
    private val progress = ShipmentProgress(status, step = 3, total = 4)
    private val window = "10 Dec · 14:00–16:00"
    private val number = "12345.0012345678"
    private val copy = UiAction("Copy tracking number", Res.drawable.symbol_content_copy) {}
    private val track = UiAction("Open tracking") {}

    @Test
    @Config(qualifiers = "w412dp-h892dp-xxhdpi")
    fun statusAndArrivalShareTheRowAboveTheActions() {
        compose.screenshot("shipment_window") { Notice(number) }
        assertTwoRows("Thu $window")
    }

    @Test
    fun compactCardStillShowsTheWeekday() {
        compose.screenshot("shipment_compact", palette = ThemeChoice(ThemeBase.Light).palette) { Notice(number) }
        assertTwoRows("Thu $window")
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun narrowCardDropsOnlyTheWeekday() {
        compose.screenshot("shipment_narrow") { Notice(number) }
        assertTwoRows(window)
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun arrivalKeepsItsWeekdayWhenThereIsNoStage() {
        compose.screenshot("shipment_estimate_only") {
            ShipmentStrip(number, progress = null, copy, track, estimate = window, weekday = "Thu")
        }
        val arrival = bounds("Thu $window")
        val id = bounds(number)
        assertEquals(id.left, arrival.left, absoluteTolerance = 1f)
        assertTrue(arrival.bottom < id.top)
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun largeTextKeepsTheFullWindowNumberAndButtonLabel() {
        val longNumber = "123456789012345678901234567890"
        compose.screenshot("shipment_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Notice(longNumber)
            }
        }
        listOf(status, window, longNumber, track.label).forEach { label ->
            val node = compose.onNodeWithText(label, useUnmergedTree = true).assertIsDisplayed()
            val results =
                buildList<TextLayoutResult> {
                    node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(this) }
                }
            val text = results.single()
            assertFalse(text.didOverflowHeight, label)
            assertFalse(text.isLineEllipsized(text.lineCount - 1), label)
        }
        assertTrue(bounds(longNumber).bottom <= bounds(track.label).top)
    }

    @Composable
    private fun Notice(id: String) {
        ShipmentStrip(id, progress, copy, track, estimate = window, weekday = "Thu")
    }

    private fun assertTwoRows(estimate: String) {
        val stage = bounds(status)
        val arrival = bounds(estimate)
        val id = bounds(number)
        val open = bounds(track.label)
        assertEquals(stage.center.y, arrival.center.y, absoluteTolerance = 1f)
        assertEquals(id.center.y, open.center.y, absoluteTolerance = 1f)
        assertTrue(stage.right < arrival.left && id.right < open.left)
        assertTrue(stage.bottom < id.top)
        compose.onNodeWithText(track.label).assertHeightIsAtLeast(Sizes.touchTarget)
    }

    private fun bounds(label: String) =
        compose
            .onNodeWithText(label, useUnmergedTree = true)
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
}
