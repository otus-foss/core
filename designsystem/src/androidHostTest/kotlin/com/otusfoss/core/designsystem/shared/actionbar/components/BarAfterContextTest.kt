package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_calendar_month
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_edit
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** At large text a context makes the bar higher. The bar that comes after it must not stay so. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class BarAfterContextTest {
    @get:Rule
    val compose = createComposeRule()
    private var bar by mutableStateOf(Bar.Save)

    @Test
    fun theNextBarIsAsHighAsOnItsOwn() {
        show()
        assertTrue(height("Save, 17:00 to 17:30") > ActionBarTokens.height)
        bar = Bar.Edit
        assertEquals(ActionBarTokens.height, height("Edit"))
    }

    @Test
    fun aBarOfTabsIsAsHighAsOnItsOwn() {
        show()
        bar = Bar.Tabs
        assertEquals(ActionBarTokens.height, height("New event"))
    }

    @Test
    fun aContextThatLeftDoesNotComeBackInALaterBar() {
        show()
        bar = Bar.Tabs
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        bar = Bar.Edit
        Snapshot.sendApplyNotifications()
        repeat(FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            assertEquals(ActionBarTokens.height, height("Edit"))
        }
    }

    private fun show() =
        compose.setContent {
            OnPage(width = 396.dp, textScale = 2f) {
                key(bar) { ActionBarHost(bar = { ActionBarOf(bar) }) {} }
            }
        }

    private fun height(name: String): Dp = compose.onNodeWithContentDescription(name).getBoundsInRoot().height

    @Composable
    private fun ActionBarOf(bar: Bar) =
        when (bar) {
            Bar.Save -> {
                ActionBar(
                    BarAction(UiAction("Save", Res.drawable.symbol_check) {}),
                    context = BarContext("17:00 to 17:30", BarToken.Date("Oct", "14")),
                )
            }

            Bar.Edit -> {
                ActionBar(BarAction(UiAction("Edit", Res.drawable.symbol_edit) {}))
            }

            Bar.Tabs -> {
                ActionBar(
                    BarAction(UiAction("New event", Res.drawable.symbol_add) {}),
                    tabs =
                        BarTabs(
                            List(TABS) { UiAction("Month", Res.drawable.symbol_calendar_month) {} },
                            selected = 0,
                        ),
                )
            }
        }

    private enum class Bar { Save, Edit, Tabs }
}

private const val TABS = 4
private const val FRAMES = 10
