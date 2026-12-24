package com.otusfoss.core.designsystem.shared.panels.components

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.otusfoss.core.designsystem.screenshot.shotPath
import com.otusfoss.core.designsystem.screenshot.windowBitmap
import com.otusfoss.core.designsystem.shared.controls.elements.Chip
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.panels.components.ChipPlacement
import com.otusfoss.core.designsystem.shared.panels.components.ContextPanel
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w320dp-h800dp-mdpi")
class PanelRailViewportTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun scrolledPillReachesTheLeftPanelEdge() {
        assertScrolledEdge(LayoutDirection.Ltr)
    }

    @Test
    fun scrolledPillReachesTheRightPanelEdgeInRtl() {
        assertScrolledEdge(LayoutDirection.Rtl)
    }

    @Test
    fun aChipThatFillsTheRailHasItsWidthFromTheFirstFrame() {
        val widths = mutableListOf<Int>()
        compose.setContent {
            OtusTheme {
                ContextPanel(
                    placement = ChipPlacement.Overlapping,
                    chips = { Box(Modifier.fillRail().onSizeChanged { widths += it.width }) { Chip("Grace", {}) } },
                ) { BasicText("Notes") }
            }
        }
        compose.waitForIdle()

        assertEquals("The chip changed its width: $widths", 1, widths.size)
    }

    @Test
    fun aChipThatFillsTheRailEndsOneGapBeforeTheAction() {
        compose.setContent {
            OtusTheme {
                ContextPanel(
                    placement = ChipPlacement.Overlapping,
                    trailingAction = { IconButton("More filters", {}) { BasicText("+") } },
                    chips = { Box(Modifier.fillRail().testTag("chip")) { Chip("Grace", {}) } },
                ) { BasicText("Notes") }
            }
        }
        val chip = compose.onNodeWithTag("chip").fetchSemanticsNode().boundsInRoot
        val action = compose.onNodeWithContentDescription("More filters").fetchSemanticsNode().boundsInRoot
        val drawnInset = PanelTokens.railInset - PanelTokens.panelInset

        assertEquals(PanelTokens.railGap.value, action.left + drawnInset.value - chip.right, 0.5f)
    }

    private fun assertScrolledEdge(direction: LayoutDirection) {
        showPanel(direction)
        val panel = compose.onNodeWithTag("panel").fetchSemanticsNode().boundsInRoot
        val action = compose.onNodeWithContentDescription("More filters").fetchSemanticsNode().boundsInRoot
        val rail = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange))
        val viewport = rail.fetchSemanticsNode().boundsInRoot
        // The trailing action keeps the panel's side inset; the scrolling rail reaches the edge.
        val inset = PanelTokens.panelInset.value * compose.activity.resources.displayMetrics.density
        assertEquals(panel.left, if (direction == LayoutDirection.Ltr) viewport.left else action.left - inset, 0.5f)
        assertEquals(panel.right, if (direction == LayoutDirection.Rtl) viewport.right else action.right + inset, 0.5f)

        // Past the rail's inset, which scrolls with the pills.
        val density = compose.activity.resources.displayMetrics.density
        rail.performSemanticsAction(SemanticsActions.ScrollBy) {
            it(24f + PanelTokens.railInset.value * density, 0f)
        }
        val pill = compose.onNodeWithText("Sender filters").fetchSemanticsNode().boundsInRoot
        // Just past the edge fade, where the scrolled pill shows at full strength.
        val past = Sizes.edgeFade.value * density + 4f
        val x = if (direction == LayoutDirection.Ltr) panel.left + past else panel.right - past
        val bitmap = snapshot(direction)
        assertNotEquals(
            "A scrolled pill must run under the edge fade instead of stopping at the rail inset",
            OtusColors.bgRegular.toArgb(),
            // Inside the pill above its label, clear of glyph edges and of the ring around the pill.
            bitmap.getPixel(x.toInt(), (pill.center.y - LABEL_CLEARANCE * density).toInt()),
        )
        bitmap.recycle()
        assertEquals(action, compose.onNodeWithContentDescription("More filters").fetchSemanticsNode().boundsInRoot)
    }

    private fun showPanel(direction: LayoutDirection) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                OtusTheme {
                    Box(Modifier.fillMaxSize().background(OtusColors.bgRegular).padding(horizontal = 12.dp)) {
                        ContextPanel(
                            modifier = Modifier.testTag("panel"),
                            placement = ChipPlacement.Overlapping,
                            trailingAction = { IconButton("More filters", {}) { BasicText("+") } },
                            chips = {
                                listOf(
                                    "Sender filters",
                                    "Date filters",
                                    "Inboxes filters",
                                    "Mail filters",
                                ).forEach { label ->
                                    item(label) { Chip(label, {}) }
                                }
                            },
                        ) { BasicText("Search your mailbox") }
                    }
                }
            }
        }
    }

    private fun snapshot(direction: LayoutDirection): Bitmap {
        val bitmap = compose.windowBitmap()
        bitmap.captureRoboImage(shotPath("context_panel_scroll_edge_${direction.name.lowercase()}"))
        return bitmap
    }
}

/** How far above a pill's middle its fill shows clear of the label, in dp. */
private const val LABEL_CLEARANCE = 11f
