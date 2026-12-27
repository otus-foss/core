package com.otusfoss.core.designsystem.shared.controls.elements

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.drawnWindow
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FadingTextTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var text by mutableStateOf("Invoice 1042")
    private var keepsEnd by mutableStateOf(false)

    @Test
    fun theFirstFrameOfACutTextIsItsLast() {
        show()
        listOf("Invoice for January from the water works", "תשלום החשבון השנתי של המים והחשמל לדירה")
            .forEach { cut ->
                val before = drawn()
                compose.mainClock.autoAdvance = false
                compose.runOnIdle { text = cut }
                val first = generateSequence(::nextFrame).take(FRAMES).firstOrNull { !it.sameAs(before) }
                compose.mainClock.autoAdvance = true
                compose.waitForIdle()
                assertNotNull(first, "No frame showed \"$cut\"")
                assertTrue(first.sameAs(drawn()), "\"$cut\" changed after its first frame")
            }
    }

    @Test
    fun aCutTextCanKeepItsEndInstead() {
        text = "$LONG_ADDRESS.net"
        show()
        val startKept = drawn()
        compose.runOnIdle { text = "$LONG_ADDRESS.org" }
        compose.waitForIdle()
        assertTrue(startKept.sameAs(drawn()), "The hidden end changed what shows")

        compose.runOnIdle { keepsEnd = true }
        compose.waitForIdle()
        val endKept = drawn()
        compose.runOnIdle { text = "$LONG_ADDRESS.net" }
        compose.waitForIdle()
        assertFalse(endKept.sameAs(drawn()), "The end does not show")
    }

    @Test
    fun aLineBreakBecomesASpaceSoNothingHidesWithoutASign() {
        text = "550 no user\r\nThe address is not known here"
        show()
        compose.onNodeWithText("550 no user The address is not known here").assertIsDisplayed()
    }

    private fun show() =
        compose.setContent {
            OtusTheme {
                Box {
                    FadingText(text, Modifier.width(200.dp), OtusColors.text1, TypeScale.body, keepsEnd = keepsEnd)
                }
            }
        }

    private fun nextFrame(): Bitmap {
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        return drawn()
    }

    private fun drawn(): Bitmap = compose.runOnUiThread { compose.drawnWindow() }

    private companion object {
        const val FRAMES = 5
        const val LONG_ADDRESS = "grace.hopper.accounts-department@secure-invoices.example"
    }
}
