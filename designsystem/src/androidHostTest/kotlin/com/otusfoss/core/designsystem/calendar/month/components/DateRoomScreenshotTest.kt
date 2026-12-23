package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.SchedulePage
import com.otusfoss.core.designsystem.calendar.month.TODAY
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

private const val LANDSCAPE_PHONE = "w800dp-h360dp-xhdpi"

/** The panel with its room of days at every stop and in between, at the size of the design screens. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class DateRoomScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rest() = shot("date_room_rest")

    @Test
    fun halfToMonth() = shot("date_room_half_month", open = { halfway(DateStop.Month) })

    @Test
    fun month() = shot("date_room_month", open = { show(DateStop.Month) })

    @Test
    fun restingMonth() = shot("date_room_resting_month", ScheduleDays(sampleDates()).apply { restsAt = DateStop.Month })

    @Test
    fun halfToYear() = shot("date_room_half_year", open = { halfway(DateStop.Year) })

    @Test
    fun year() = shot("date_room_year", open = { show(DateStop.Year) })

    @Test
    fun threeDays() = shot("date_room_three_days", ScheduleDays(sampleDates(TODAY..LocalDate(2026, 10, 16))))

    @Test
    fun bandOverTheWeeksEnd() =
        shot(
            "date_room_band_over_week_end",
            ScheduleDays(sampleDates(LocalDate(2026, 10, 17)..LocalDate(2026, 10, 19))),
            open = { show(DateStop.Month) },
        )

    @Test
    fun sundayStart() =
        shot(
            "date_room_sunday_start",
            ScheduleDays(sampleDates(weekStart = DayOfWeek.SUNDAY)),
            open = { show(DateStop.Month) },
        )

    @Test
    fun largeText() = shot("date_room_large_text", fontScale = 2f)

    @Test
    fun largeTextMonth() = shot("date_room_large_text_month", fontScale = 2f, open = { show(DateStop.Month) })

    @Test
    fun largeTextYear() = shot("date_room_large_text_year", fontScale = 2f, open = { show(DateStop.Year) })

    @Test
    fun rightToLeft() = shot("date_room_rtl", direction = LayoutDirection.Rtl, open = { show(DateStop.Month) })

    @Test
    fun light() =
        shot("date_room_light", palette = ThemeChoice(ThemeBase.Light).palette, open = { show(DateStop.Month) })

    @Test
    fun black() = shot("date_room_black", palette = ThemeChoice(ThemeBase.Black).palette)

    @Test
    @Config(qualifiers = LANDSCAPE_PHONE)
    fun landscapeMonth() = shot("date_room_landscape_month", open = { show(DateStop.Month) })

    @Test
    @Config(qualifiers = LANDSCAPE_PHONE)
    fun landscapeYear() = shot("date_room_landscape_year", open = { show(DateStop.Year) })

    private fun shot(
        name: String,
        days: ScheduleDays = ScheduleDays(sampleDates()),
        palette: OtusPalette = OtusPalette.Otus,
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
        open: ScheduleDays.() -> Unit = {},
    ) = compose.screenScreenshot(name, act = { days.open() }, palette = palette) {
        Scaled(fontScale, direction) { WithBackDispatcher { SchedulePage(days) } }
    }

    @Composable
    private fun Scaled(
        fontScale: Float,
        direction: LayoutDirection,
        content: @Composable () -> Unit,
    ) {
        val density = Density(LocalDensity.current.density, fontScale)
        val locals = arrayOf(LocalDensity provides density, LocalLayoutDirection provides direction)
        CompositionLocalProvider(*locals, content = content)
    }

    private fun ScheduleDays.show(stop: DateStop): Float {
        compose.runOnIdle { room.show(stop) }
        return compose.runOnIdle { room.expansion.height }
    }

    /** Leaves the panel half way from the stop before [stop] to [stop], as a drag would. */
    private fun ScheduleDays.halfway(stop: DateStop) {
        val top = show(stop)
        val bottom = show(DateStop.entries[stop.ordinal - 1])
        compose.runOnIdle { room.expansion.drag((top - bottom) / 2) }
    }
}
