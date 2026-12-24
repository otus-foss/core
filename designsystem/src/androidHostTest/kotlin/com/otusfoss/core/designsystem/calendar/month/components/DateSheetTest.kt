package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.otusfoss.core.designsystem.calendar.month.DESIGN_PHONE
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.calendar.month.tap
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/** The date sheet: a tap marks a day, and only Done hands it over. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = DESIGN_PHONE)
class DateSheetTest {
    @get:Rule
    val compose = createComposeRule()
    private val picked = mutableListOf<LocalDate>()

    private fun show(allowed: ClosedRange<LocalDate>? = null) {
        compose.setContent {
            OtusTheme {
                val dates = sampleDates().copy(allowed = allowed)
                WithBackDispatcher { DateSheet(dates, onDismiss = {}, onConfirm = { picked += it }) }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun doneGivesTheTappedDay() {
        show()
        compose.tap("Friday, 23 October")
        compose.onNodeWithContentDescription("Friday, 23 October").assertIsSelected()
        assertEquals(emptyList(), picked)
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()
        assertEquals(listOf(LocalDate(2026, 10, 23)), picked)
    }

    @Test
    fun theArrowsTurnTheMonthWithoutPicking() {
        show()
        compose.tap("Next month")
        compose.onNodeWithText("November 2026").assertExists()
        compose.tap("Previous month")
        compose.tap("Previous month")
        compose.onNodeWithText("September 2026").assertExists()
        assertEquals(emptyList(), picked)
    }

    @Test
    fun aDayOutsideTheAllowedOnesCannotBePicked() {
        show(LocalDate(2026, 10, 12)..LocalDate(2026, 11, 20))
        compose.onNodeWithContentDescription("Friday, 9 October").assertIsNotEnabled()
        compose.tap("Friday, 23 October")
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()
        assertEquals(listOf(LocalDate(2026, 10, 23)), picked)
    }

    @Test
    fun noMonthTurnsPastTheAllowedDays() {
        show(LocalDate(2026, 10, 12)..LocalDate(2026, 11, 20))
        compose.onNodeWithContentDescription("Previous month").assertIsNotEnabled()
        compose.onNodeWithText("October 2026").assertExists()
        swipeDays(SWIPE)
        compose.onNodeWithText("October 2026").assertExists()
        swipeDays(-SWIPE)
        compose.onNodeWithText("November 2026").assertExists()
        compose.onNodeWithContentDescription("Next month").assertIsNotEnabled()
    }

    private fun swipeDays(by: Float) {
        compose.onNodeWithContentDescription("Friday, 23 October").performTouchInput {
            swipe(center, center + Offset(by, 0f))
        }
        compose.waitForIdle()
    }

    private companion object {
        const val SWIPE = 600f
    }
}
