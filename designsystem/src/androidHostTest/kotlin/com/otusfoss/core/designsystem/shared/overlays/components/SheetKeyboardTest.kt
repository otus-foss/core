package com.otusfoss.core.designsystem.shared.overlays.components

import android.graphics.Insets
import android.view.WindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.otusfoss.core.designsystem.SizedWindow
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A sheet's window hears of every keyboard on screen, also of one that belongs to the page below. The
 * height it holds for its own keyboard does not carry over to a window of another size.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h892dp-xhdpi")
class SheetKeyboardTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aKeyboardLeftFromThePageDoesNotLiftTheSheet() {
        show { Text("Never") }
        val own = sheetHeight()
        listOf(KEYBOARD, 0.dp).forEach { keyboard ->
            raise(keyboard)
            assertEquals(own, sheetHeight())
        }
    }

    @Test
    fun theSheetsOwnKeyboardLiftsItAndItsTopStaysWhenThatCloses() {
        show { InputField("Name", "", {}) }
        val own = sheetHeight()
        compose.onNode(hasSetTextAction()).performClick()
        listOf(KEYBOARD, 0.dp).forEach { keyboard ->
            raise(keyboard)
            assertEquals(own + KEYBOARD, sheetHeight())
        }
    }

    @Test
    fun aWindowOfAnotherSizeLetsGoOfTheHeldHeight() {
        var extra by mutableStateOf(EXTRA)
        val window = SizedWindow(IntSize(824, 1784))
        show(window) { Spacer(Modifier.height(extra)) }
        val tall = sheetHeight()

        extra = 0.dp
        compose.waitForIdle()
        assertEquals(tall, sheetHeight())

        window.containerSize = IntSize(1784, 824)
        compose.waitForIdle()
        assertEquals(tall - EXTRA, sheetHeight())
    }

    private fun show(
        window: WindowInfo? = null,
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            CompositionLocalProvider(LocalWindowInfo provides (window ?: LocalWindowInfo.current)) {
                OtusTheme { SheetFrame(TITLE, {}) { content() } }
            }
        }
        compose.waitForIdle()
    }

    private fun sheetHeight(): Dp =
        compose
            .onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, TITLE))
            .getBoundsInRoot()
            .height

    /** Tells the sheet's window of a keyboard [height] high, or with none of one that has closed. */
    private fun raise(height: Dp) {
        compose.runOnUiThread {
            val view = checkNotNull(ShadowDialog.getLatestDialog().window).decorView
            val keyboard = (height.value * view.resources.displayMetrics.density).toInt()
            val insets =
                WindowInsets
                    .Builder()
                    .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, keyboard))
                    .setVisible(WindowInsets.Type.ime(), keyboard > 0)
                    .build()
            view.dispatchApplyWindowInsets(insets)
        }
        compose.waitForIdle()
    }

    private companion object {
        const val TITLE = "Repeat"
        val KEYBOARD = 300.dp
        val EXTRA = 100.dp
    }
}
