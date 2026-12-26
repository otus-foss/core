package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w428dp-h892dp-xhdpi")
class TimeGridScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun day() = compose.screenshot("grid_day") { Day(listOf(DemoGrid.wednesday), DemoGrid.day) }

    @Test
    fun dayLight() =
        compose.screenshot("grid_day_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Day(listOf(DemoGrid.wednesday), DemoGrid.day)
        }

    @Test
    fun threeDays() = compose.screenshot("grid_three_days") { Day(DemoGrid.threeDays, DemoGrid.week) }

    @Test
    fun threeDaysWithLargeText() =
        compose.screenshot("grid_three_days_large_text") {
            LargeText { Day(DemoGrid.threeDays, DemoGrid.week) }
        }

    @Test
    fun threeDaysRightToLeft() =
        compose.screenshot("grid_three_days_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Day(DemoGrid.threeDays, DemoGrid.week)
            }
        }

    @Test
    fun edgeCases() =
        compose.screenshot("grid_states") { Day(DemoGrid.threeDays, edgeBlocks, opensAt = LocalTime(0, 0)) }

    private val edgeBlocks: List<GridBlock> =
        run {
            val (first, second, third) = DemoGrid.threeDays

            fun on(
                title: String,
                day: LocalDate,
                from: String,
                until: String,
                proposed: Boolean = false,
            ) = DemoGrid.event(title, "Studio 3", FolderColor.Purple, day, from, until, proposed)
            listOf(
                DemoGrid.wholeDays("Trade fair", FolderColor.Teal, first, third),
                DemoGrid.wholeDays("Holiday", FolderColor.Red, second, third, proposed = true),
                DemoGrid.wholeDays("Deadline", FolderColor.Yellow, second, DemoGrid.threeDays.last()),
                DemoGrid.wholeDays("Visit", FolderColor.Green, first, second).copy(declined = true),
                on("Night shift", first, "00:00", "01:30"),
                on("Proposed talk", first, "02:00", "03:00", proposed = true),
                on("Declined talk", first, "03:00", "04:00").copy(declined = true),
                on("Ping", first, "04:00", "04:05"),
                on("After ping", first, "04:10", "05:00"),
                on("One", second, "01:00", "02:30"),
                on("Two", second, "01:00", "02:30"),
                on("Three", second, "01:00", "02:30"),
                on("Workshop", third, "00:30", "04:30"),
                on("Break", third, "01:30", "02:00"),
                on("Debrief", third, "02:30", "03:30"),
            )
        }

    @Composable
    private fun Day(
        days: List<LocalDate>,
        blocks: List<GridBlock>,
        opensAt: LocalTime = LocalTime(8, 0),
    ) {
        GridPage(height = 653) { padding ->
            TimeGrid(
                days,
                blocks,
                today = DemoGrid.wednesday,
                scroll = rememberTimeGridScroll(opensAt),
                onBlock = {},
                onHold = {},
                contentPadding = padding,
            )
        }
    }
}

@Composable
internal fun LargeText(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f), content = content)
}
