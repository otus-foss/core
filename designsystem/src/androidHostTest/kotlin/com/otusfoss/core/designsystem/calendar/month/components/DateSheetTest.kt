package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

    private fun show() {
        compose.setContent {
            OtusTheme {
                WithBackDispatcher { DateSheet(sampleDates(), onDismiss = {}, onConfirm = { picked += it }) }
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
}
