package com.otusfoss.core.designsystem.shared.settings.components

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.otusfoss.core.designsystem.screenshot.windowBitmap
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/** A description that changes while its row is on screen moves what follows without a jump. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w320dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingDescriptionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val description = mutableStateOf(LONG)

    private fun show() {
        compose.setContent {
            OtusTheme {
                Column { SettingToggleRow("Find more dates", true, {}, description = description.value) }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private fun height(): Int =
        compose
            .onNode(isToggleable())
            .fetchSemanticsNode()
            .size.height

    /** The row's height in each frame after it says [text] instead. */
    private fun heightsWhileSaying(text: String): List<Int> {
        compose.runOnIdle { description.value = text }
        return List(FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
            height()
        }
    }

    @Test
    fun theRowShrinksAndGrowsStepByStep() {
        show()
        val tall = height()

        val shrinking = heightsWhileSaying(SHORT)
        val growing = heightsWhileSaying(LONG)

        val low = shrinking.last()
        assertTrue("$tall to $low", low < tall)
        assertEquals(shrinking.sortedDescending(), shrinking)
        assertEquals(growing.sorted(), growing)
        assertEquals(tall, growing.last())
        (listOf(tall) + shrinking + growing).zipWithNext { one, next ->
            assertTrue("from $one to $next in one frame", abs(one - next) < (tall - low))
        }
    }

    /** Two frames bring the new number to the screen. A fade would still run then. */
    @Test
    fun aNumberThatCountsChangesInPlace() {
        description.value = "Downloading, 45%"
        show()

        compose.runOnIdle { description.value = "Downloading, 46%" }
        val changed = rowAfter(frames = 2)

        compose.onNodeWithText("Downloading, 46%").assertExists()
        compose.onNodeWithText("Downloading, 45%").assertDoesNotExist()
        assertTrue(changed.sameAs(rowAfter(FRAMES)))
    }

    private fun rowAfter(frames: Int): Bitmap {
        repeat(frames) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        return compose.windowBitmap()
    }

    private companion object {
        const val LONG = "Reads what people write, on this device. Downloads 13.2 MB"
        const val SHORT = "Downloading, 0%"
        const val FRAMES = 40
    }
}
