package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import kotlinx.datetime.LocalTime
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w428dp-h892dp-xhdpi")
class AvailabilityScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun clash() = compose.screenshot("grid_availability_clash") { Grid("11:00", "12:00") }

    @Test
    fun free() = compose.screenshot("grid_availability_free") { Grid("10:15", "11:15") }

    @Test
    fun light() =
        compose.screenshot("grid_availability_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Grid("11:00", "12:00")
        }

    @Test
    fun morePeopleThanFit() =
        compose.screenshot("grid_availability_people") {
            val more = listOf("Mara", "Alex").map { AvailabilityColumn(it, emptyList()) }
            Grid("11:00", "12:00", DemoGrid.people + more)
        }

    @Test
    fun largeText() = compose.screenshot("grid_availability_large_text") { LargeText { Grid("11:00", "12:00") } }

    @Composable
    private fun Grid(
        from: String,
        until: String,
        people: List<AvailabilityColumn> = DemoGrid.people,
    ) {
        GridPage(height = 692) { padding ->
            AvailabilityGrid(
                DemoGrid.wednesday,
                people,
                scroll = rememberTimeGridScroll(LocalTime(9, 0)),
                outline = DemoGrid.at(from)..DemoGrid.at(until),
                contentPadding = padding,
            )
        }
    }
}
