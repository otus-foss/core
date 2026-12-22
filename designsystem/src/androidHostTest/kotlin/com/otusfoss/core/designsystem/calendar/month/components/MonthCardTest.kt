package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.calendar.month.DESIGN_PHONE
import com.otusfoss.core.designsystem.calendar.month.OCTOBER
import com.otusfoss.core.designsystem.calendar.month.ScheduleDays
import com.otusfoss.core.designsystem.calendar.month.TODAY
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.calendar.month.tap
import com.otusfoss.core.designsystem.shared.panels.components.ChipPlacement
import com.otusfoss.core.designsystem.shared.panels.components.ContextPanel
import com.otusfoss.core.designsystem.shared.panels.elements.PanelNavigation
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/** A month on the page: the pill's arrows and Today, and the card's days. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = DESIGN_PHONE)
class MonthCardTest {
    @get:Rule
    val compose = createComposeRule()
    private val days = ScheduleDays(sampleDates())

    @Composable
    private fun MonthView() {
        val away = days.month != OCTOBER || days.selected.start != TODAY
        Column(Modifier.fillMaxSize().background(OtusColors.bgRegular)) {
            ContextPanel(
                navigation = { PanelNavigation("Open navigation", {}) },
                placement = ChipPlacement.None,
            ) {
                MonthPill(
                    days.month,
                    onPrevious = { days.month = days.month.plus(-1, DateTimeUnit.MONTH) },
                    onNext = { days.month = days.month.plus(1, DateTimeUnit.MONTH) },
                    onToday =
                        {
                            days.month = OCTOBER
                            days.select(TODAY..TODAY)
                        }.takeIf { away },
                )
            }
            MonthCard(
                days.month,
                days.dates,
                onSelect = { days.select(it..it) },
                onShow = { days.month = it },
            )
        }
    }

    private fun show() {
        compose.setContent { OtusTheme { MonthView() } }
        compose.waitForIdle()
    }

    @Test
    fun theArrowsTurnTheMonthAndTodayLeadsBack() {
        show()
        compose.onNodeWithText("Today").assertDoesNotExist()
        compose.tap("Next month")
        assertEquals(YearMonth(2026, 11), days.month)
        compose.tap("Show today")
        assertEquals(OCTOBER, days.month)
        compose.onNodeWithText("Today").assertDoesNotExist()
        compose.tap("Previous month")
        assertEquals(SEPTEMBER, days.month)
    }

    @Test
    fun aTappedDayIsSelectedAndOffersToday() {
        show()
        compose.tap("Saturday, 24 October, 1 calendar with events")
        assertEquals(LocalDate(2026, 10, 24), days.selected.start)
        compose.onNodeWithContentDescription("Saturday, 24 October, 1 calendar with events").assertIsSelected()
        compose.onNodeWithText("Today").performClick()
        compose.waitForIdle()
        assertEquals(TODAY, days.selected.start)
    }

    @Test
    fun withTheSelectionOffNoDayIsMarked() {
        days.dates = days.dates.copy(showsSelection = false)
        show()
        compose
            .onNodeWithContentDescription(
                "Wednesday, 14 October, today, 3 calendars with events",
            ).assertIsNotSelected()
    }

    @Test
    fun theLongestMonthFitsBesideTodayInFull() {
        days.month = SEPTEMBER
        show()
        compose.onNodeWithText("September 2026").assertIsDisplayed()
        compose.onNodeWithText("Today").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = NARROW_PHONE)
    fun theMonthIsShortWhereTodayLeavesNoRoomForAllOfIt() {
        show()
        compose.onNodeWithText("October 2026").assertIsDisplayed()
        compose.tap("Previous month")
        compose.onNodeWithText("Sep 2026").assertIsDisplayed()
        compose.onNodeWithContentDescription("September 2026").assertIsDisplayed()
        compose.tap("Show today")
        compose.onNodeWithText("October 2026").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = NARROW_PHONE)
    fun everyDayAndArrowIsATouchTargetOnANarrowPhone() {
        show()
        listOf("Next month", "Previous month", "Thursday, 8 October").forEach {
            compose
                .onNodeWithContentDescription(it)
                .assertWidthIsAtLeast(Sizes.touchTarget)
                .assertHeightIsAtLeast(Sizes.touchTarget)
        }
    }

    private companion object {
        const val NARROW_PHONE = "w360dp-h640dp-mdpi"
        val SEPTEMBER = YearMonth(2026, 9)
    }
}
