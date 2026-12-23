package com.otusfoss.core.designsystem.shared.controls.elements

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.screenshot.windowBitmap
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertTrue
import android.graphics.Color as AndroidColor

/** Rolling words keep the text's own word order under a right-to-left layout, and fade where it is cut. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class RollingWordsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun showRightToLeft(text: String) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { RollingWords(text) }
        }
        compose.waitForIdle()
    }

    private fun left(word: String) = compose.onNodeWithText(word).getBoundsInRoot().left

    @Test
    fun englishReadsLeftToRightUnderARightToLeftLayout() {
        showRightToLeft("New mail")
        assertTrue(left("New") < left("mail"))
    }

    @Test
    fun hebrewReadsRightToLeft() {
        showRightToLeft("דואר חדש")
        assertTrue(left("דואר") > left("חדש"))
    }

    @Test
    fun aNumberKeepsItsDigitsInOrderInRightToLeftText() {
        showRightToLeft("הצג 12")
        assertTrue(left("1") < left("2"))
        assertTrue(left("הצג") > left("1"))
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun aLabelThatIsCutFadesAtItsEnd() {
        assertCut("Archive every newsletter from last year", fadedAtRight = true)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun rightToLeftTextThatIsCutFadesAtItsEnd() {
        assertCut("דואר חדש בתיבת הדואר הנכנס שלך", fadedAtRight = false)
    }

    /** Checks that [text], in too little room, is faint at the edge where it ends and dark where it starts. */
    private fun assertCut(
        text: String,
        fadedAtRight: Boolean,
    ) {
        compose.setContent {
            Box(Modifier.size(LABEL_WIDTH, LABEL_HEIGHT).background(Color.White)) {
                RollingWords(text, style = TextStyle(Color.Black, 16.sp))
            }
        }
        val label = compose.windowBitmap().let { Bitmap.createBitmap(it, 0, 0, px(LABEL_WIDTH), px(LABEL_HEIGHT)) }
        val left = darkest(label, 0 until px(EDGE))
        val right = darkest(label, label.width - px(EDGE) until label.width)
        val (start, end) = if (fadedAtRight) left to right else right to left
        assertTrue(start < DARK, "The start is at $start")
        assertTrue(end > FAINT, "The end is at $end")
    }

    private fun px(size: Dp): Int = with(compose.density) { size.roundToPx() }

    private fun darkest(
        label: Bitmap,
        columns: IntRange,
    ): Int = columns.minOf { x -> (0 until label.height).minOf { y -> AndroidColor.red(label.getPixel(x, y)) } }

    private companion object {
        val LABEL_WIDTH = 96.dp
        val LABEL_HEIGHT = 32.dp

        /** The strip checked at each edge, well inside the fade. */
        val EDGE = 5.dp
        const val DARK = 100
        const val FAINT = 180
    }
}
