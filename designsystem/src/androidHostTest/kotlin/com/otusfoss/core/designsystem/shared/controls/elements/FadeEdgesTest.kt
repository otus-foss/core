package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.activity.ComponentActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.drawnWindow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w320dp-h800dp-mdpi")
class FadeEdgesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val scroll = ScrollState(0)

    @Test
    fun anEdgeFadesOnlyWhileThereIsMorePastIt() {
        compose.setContent {
            Box(
                Modifier
                    .requiredSize(100.dp)
                    .background(Color.Black)
                    .testTag("list")
                    .fadeEdges(scroll)
                    .verticalScroll(scroll),
            ) { Box(Modifier.requiredSize(100.dp, 300.dp).background(Color.White)) }
        }
        assertEquals("at the start", FULL to FADED, edgesAt(0))
        assertEquals("in between", FADED to FADED, edgesAt(100))
        assertEquals("at the end", FADED to FULL, edgesAt(200))
    }

    /** How the top and the bottom edge look scrolled to [value]; the middle never fades. */
    private fun edgesAt(value: Int): Pair<String, String> {
        compose.runOnIdle { runBlocking { scroll.scrollTo(value) } }
        val bounds = compose.onNodeWithTag("list").fetchSemanticsNode().boundsInRoot
        return compose.runOnIdle {
            val window = compose.drawnWindow()
            val look = { y: Float ->
                val gray = Color(window.getPixel(bounds.center.x.toInt(), y.toInt())).red
                if (gray == 1f) {
                    FULL
                } else if (gray < NEARLY_GONE) {
                    FADED
                } else {
                    "$gray"
                }
            }
            assertEquals(FULL, look(bounds.center.y))
            look(bounds.top) to look(bounds.bottom - 1)
        }
    }

    private companion object {
        const val FULL = "full"
        const val FADED = "faded"
        const val NEARLY_GONE = 0.1f
    }
}
