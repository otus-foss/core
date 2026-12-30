package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.SchedulePage
import com.otusfoss.core.designsystem.calendar.month.busyDecember
import com.otusfoss.core.designsystem.calendar.month.decemberDates
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.YearMonth
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** The month with its events as lines and dots, open on their names, and on the way between the two. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class OpenMonthScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rest() = shot("open_month_rest", open = 0f)

    @Test
    fun restLight() = shot("open_month_rest_light", open = 0f, palette = light)

    @Test
    fun half() = shot("open_month_half", open = 0.5f)

    @Test
    fun open() = shot("open_month")

    @Test
    fun openLight() = shot("open_month_light", palette = light)

    @Test
    fun openBlack() = shot("open_month_black", palette = ThemeChoice(ThemeBase.Black).palette)

    @Test
    fun busy() = shot("open_month_busy", decemberDates(busyDecember))

    @Test
    fun busyHalf() = shot("open_month_busy_half", decemberDates(busyDecember), open = 0.6f)

    @Test
    fun rightToLeft() = shot("open_month_rtl", direction = LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun narrow() = shot("open_month_narrow", decemberDates(busyDecember).copy(weekStart = DayOfWeek.SUNDAY))

    @Test
    fun largeText() = shot("open_month_large_text", fontScale = 2f)

    @Test
    fun strip() = shot("open_month_strip", restsAt = DateStop.Week, open = 0f)

    private fun shot(
        name: String,
        dates: CalendarDates = decemberDates(),
        open: Float = 1f,
        palette: OtusPalette = OtusPalette.Otus,
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
        restsAt: DateStop = DateStop.Month,
    ) {
        val days = ScheduleDays(dates, YearMonth(2026, 12)).apply { this.restsAt = restsAt }
        val act = { if (open > 0f) days.openBy(open) }
        compose.screenScreenshot(name, act = { act() }, palette = palette) {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density, LocalLayoutDirection provides direction) {
                WithBackDispatcher { SchedulePage(days) }
            }
        }
    }

    /** Leaves the month open by [share], as a drag would. */
    private fun ScheduleDays.openBy(share: Float) {
        compose.runOnIdle { room.show(DateStop.Events) }
        compose.runOnIdle { room.expansion.drag((share - 1f) * room.expansion.height) }
    }

    private companion object {
        val light = ThemeChoice(ThemeBase.Light).palette
    }
}
