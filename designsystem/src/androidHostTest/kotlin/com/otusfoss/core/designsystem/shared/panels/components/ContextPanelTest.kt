package com.otusfoss.core.designsystem.shared.panels.components

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.screenshot.windowBitmap
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h892dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ContextPanelTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun showPlayground(fontScale: Float = 1f) {
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                OtusTheme { ContextPanelPlayground() }
            }
        }
    }

    @Test
    fun searchSelectionAndFiltersAreControlledByScreen() {
        showPlayground()
        compose.onNodeWithContentDescription("Search mailbox").performClick()
        compose.onNodeWithText("People").performClick().assertIsOn()
        compose.onNode(hasSetTextAction()).performTextInput("meeting")
        val searchImage = compose.windowBitmap()
        val people = compose.onNodeWithText("People").fetchSemanticsNode().boundsInRoot
        val density = compose.activity.resources.displayMetrics.density
        val gapY = (people.center.y - (Sizes.chipHeight.value / 2 + 1) * density).toInt()
        assertEquals(OtusColors.bgRegular.toArgb(), searchImage.getPixel(people.center.x.toInt(), gapY))
        assertTrue(people.height >= Sizes.touchTarget.value * density)
        compose.onNodeWithContentDescription("Open filters").performClick()
        compose.onNodeWithText("Has attachments").performClick().assertIsOn()
        compose.onNodeWithContentDescription("Done").performClick()
        compose.onNodeWithContentDescription("Back to inbox").performClick()
        compose.onNodeWithContentDescription("Search mailbox").assertIsDisplayed()
        compose.onNodeWithText("Metadata").performClick()
        compose.onNodeWithText("Design review").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun narrowLayoutKeepsActionFixedWhileChipsScroll() {
        showPlayground()
        compose.onNodeWithContentDescription("Search mailbox").performClick()
        val before = compose.onNodeWithContentDescription("Open filters").fetchSemanticsNode().boundsInRoot
        compose.onNodeWithText("Mails").performScrollTo().assertIsDisplayed()
        val after = compose.onNodeWithContentDescription("Open filters").fetchSemanticsNode().boundsInRoot
        assertEquals(before, after)
        compose.onNodeWithText("Mails").performClick().assertIsOn()
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun heldEdgeDragsKeepPillsAndCutoutsTogether() {
        showPlayground()
        compose.onNodeWithContentDescription("Search mailbox").performClick()
        assertEdgePullUnchanged("start", 80f)
        compose.onNodeWithText("Mails").performScrollTo().assertIsDisplayed()
        // Past the rail's end inset too, so the pull starts at the true end.
        compose
            .onNode(
                SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange) and
                    hasAnyDescendant(hasText("People")),
            ).performSemanticsAction(SemanticsActions.ScrollBy) { it(SCROLL_TO_END, 0f) }
        assertEdgePullUnchanged("end", -80f)
    }

    private fun assertEdgePullUnchanged(
        name: String,
        distance: Float,
    ) {
        val rail =
            compose.onNode(
                SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange) and
                    hasAnyDescendant(hasText("People")),
            )
        val bounds = rail.fetchSemanticsNode().boundsInRoot
        val before = compose.windowBitmap()
        rail.performTouchInput {
            // In the rail's inset at the edge being pulled, so no pill shows press feedback.
            down(if (distance > 0) centerLeft + Offset(1f, 0f) else centerRight - Offset(1f, 0f))
            moveBy(Offset(distance, 0f), delayMillis = 200)
        }
        val held = compose.windowBitmap()
        rail.performTouchInput { up() }
        val width = bounds.width.toInt()
        val height = bounds.height.toInt()
        val expected = IntArray(width * height)
        val actual = IntArray(width * height)
        before.getPixels(expected, 0, width, bounds.left.toInt(), bounds.top.toInt(), width, height)
        held.getPixels(actual, 0, width, bounds.left.toInt(), bounds.top.toInt(), width, height)
        assertArrayEquals("Held $name overscroll must not distort the pill rail", expected, actual)
    }

    @Test
    fun enlargedTextGrowsPillsAndKeepsSearchReachable() {
        showPlayground(fontScale = 2f)
        compose.onNodeWithContentDescription("Search mailbox").performClick()
        compose.onNodeWithText("People").performClick().assertIsOn()
        compose
            .onNodeWithText("Mails")
            .performScrollTo()
            .performClick()
            .assertIsOn()
        compose.onNodeWithContentDescription("Open filters").assertIsDisplayed()
    }
}

/** Further than any rail scrolls, so a scroll by it ends at the rail's end. */
private const val SCROLL_TO_END = 10_000f
