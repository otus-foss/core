package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_more_horiz
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals

/** The menu a bar's group grows into. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class GroupMenuTest {
    @get:Rule
    val compose = createComposeRule()

    private val picked = mutableListOf<String>()

    private fun openMenu(labels: List<String>) {
        val rows = labels.map { label -> UiAction(label) { picked += label } }
        val more = BarAction(UiAction("More options", Res.drawable.symbol_more_horiz) {}, menu = rows)
        compose.setContent {
            OtusTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    ActionBar(BarAction(UiAction("New contact", Res.drawable.symbol_add) {}), secondary = listOf(more))
                }
            }
        }
        compose.onNodeWithContentDescription("More options").performClick()
        compose.waitForIdle()
    }

    @Test
    fun aRowTappedAgainWhileTheMenuClosesRunsOnce() {
        openMenu(listOf("New group", "Export as vCard"))
        compose.mainClock.autoAdvance = false

        compose.onNodeWithText("Export as vCard").performTouchInput { click() }
        compose.mainClock.advanceTimeBy(CLOSING_MILLIS)
        compose.onNodeWithText("Export as vCard").performClick()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()

        assertEquals(listOf("Export as vCard"), picked)
    }

    @Test
    @Config(qualifiers = "w640dp-h320dp-land-xhdpi")
    fun theLastRowOfALongMenuCanBeReachedInAShortWindow() {
        openMenu(List(11) { "Add to team $it" } + "Delete")

        compose.onNodeWithText("Delete").performScrollTo().assertIsDisplayed()
    }

    private companion object {
        const val CLOSING_MILLIS = 48L
    }
}
