package com.otusfoss.core.designsystem.calendar.controls.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import kotlinx.datetime.DayOfWeek
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class WeekdayPickerTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun weekStartingMonday() = compose.screenshot("weekday_picker") { Picker() }

    @Test
    fun weekStartingMondayLight() =
        compose.screenshot("weekday_picker_light", palette = ThemeChoice(ThemeBase.Light).palette) { Picker() }

    @Test
    fun weekStartingMondayOnBlack() =
        compose.screenshot("weekday_picker_black", palette = ThemeChoice(ThemeBase.Black).palette) { Picker() }

    @Test
    fun lettersGrowWithLargeText() = compose.screenshot("weekday_picker_large_text") { Picker(textScale = 2f) }

    @Test
    fun theWeekStartsOnTheGivenDay() {
        compose.setContent { OtusTheme { WeekdayPicker(emptySet(), {}, weekStart = DayOfWeek.SUNDAY) } }
        val sunday =
            compose
                .onNodeWithContentDescription("Sunday")
                .fetchSemanticsNode()
                .positionInRoot.x
        val monday =
            compose
                .onNodeWithContentDescription("Monday")
                .fetchSemanticsNode()
                .positionInRoot.x
        assertTrue(sunday < monday)
    }

    @Test
    fun theLockedDayStaysPickedAndOthersToggle() {
        val toggled = mutableListOf<DayOfWeek>()
        compose.setContent {
            OtusTheme {
                WeekdayPicker(emptySet(), toggled::add, weekStart = DayOfWeek.MONDAY, locked = DayOfWeek.WEDNESDAY)
            }
        }
        compose
            .onNodeWithContentDescription("Wednesday")
            .assertIsOn()
            .assertIsNotEnabled()
            .performClick()
        compose.onNodeWithContentDescription("Friday").assertIsOff().performClick()
        assertEquals(listOf(DayOfWeek.FRIDAY), toggled)
    }

    @Composable
    private fun Picker(textScale: Float = 1f) =
        OnPage(textScale = textScale, surface = OtusColors.bgDark) {
            WeekdayPicker(
                setOf(DayOfWeek.FRIDAY),
                {},
                weekStart = DayOfWeek.MONDAY,
                modifier = Modifier.padding(horizontal = 8.dp),
                locked = DayOfWeek.WEDNESDAY,
            )
        }
}
