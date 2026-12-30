package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_calendar_month
import com.otusfoss.core.designsystem.resources.symbol_calendar_today
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_view_3_days
import com.otusfoss.core.designsystem.resources.symbol_view_agenda
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class BarTabsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun eachViewSelected() = compose.screenshot("bar_tabs") { EachView() }

    @Test
    fun eachViewSelectedLight() =
        compose.screenshot("bar_tabs_light", palette = ThemeChoice(ThemeBase.Light).palette) { EachView() }

    @Test
    fun eachViewSelectedOnBlack() =
        compose.screenshot("bar_tabs_black", palette = ThemeChoice(ThemeBase.Black).palette) { EachView() }

    @Test
    fun onANarrowPhoneThePrimaryShowsOnlyItsIcon() =
        compose.screenshot("bar_tabs_narrow") { OnPage(width = 344.dp) { Views(selected = 0) } }

    @Test
    fun labelsStayWholeWithLargeText() =
        compose.screenshot("bar_tabs_large_text") {
            OnPage(width = WIDE, textScale = 2f) { Views(selected = 2) }
        }

    @Test
    fun theTabsAndTheirPillMirrorRightToLeft() =
        compose.screenshot("bar_tabs_right_to_left") {
            OnPage(width = WIDE, direction = LayoutDirection.Rtl) { Views(selected = 0) }
        }

    @Test
    fun theEventFormsBarShowsItsDate() =
        compose.screenshot("action_bar_form_date") {
            OnPage(width = WIDE) {
                ActionBar(
                    BarAction(UiAction("Save", Res.drawable.symbol_check) {}),
                    context = BarContext("17:00 to 17:30", BarToken.Date("Oct", "14")),
                )
            }
        }

    @Composable
    private fun EachView() = OnPage(width = WIDE) { repeat(VIEWS) { Views(selected = it) } }

    @Composable
    private fun Views(selected: Int) =
        ActionBar(
            BarAction(UiAction("New event", Res.drawable.symbol_add) {}),
            tabs =
                BarTabs(
                    listOf(
                        UiAction("Agenda", Res.drawable.symbol_view_agenda) {},
                        UiAction("Day", Res.drawable.symbol_calendar_today) {},
                        UiAction("3 days", Res.drawable.symbol_view_3_days) {},
                        UiAction("Month", Res.drawable.symbol_calendar_month) {},
                    ),
                    selected,
                ),
        )
}

/** The design's bar: a 412 dp screen less the bar's inset on both sides. */
private val WIDE: Dp = 396.dp
private const val VIEWS = 4
