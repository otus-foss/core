package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import com.otusfoss.core.dateformat.DateFormatPreference
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.dateformat.currentLocalDate
import com.otusfoss.core.dateformat.formatLongDay
import com.otusfoss.core.designsystem.shared.pages.components.PageText
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
internal class DateRangePickerTest {
    @get:Rule val compose = createComposeRule()
    private val picked = mutableListOf<Pair<String?, String?>>()

    @Test
    fun daysAfterTheLatestOneAreNotOffered() {
        compose.setContent { Picker("2024-03-04", latest = LocalDate(2024, 3, 6)) }
        compose.onNodeWithContentDescription(name(LocalDate(2024, 3, 8))).assertDoesNotExist()
        tap(LocalDate(2024, 3, 5))
        assertEquals(listOf<Pair<String?, String?>>("2024-03-04" to "2024-03-05"), picked)
    }

    @Test
    fun aLaterLatestDayLetsAComingDayBePicked() {
        lateinit var tomorrow: LocalDate
        compose.setContent {
            tomorrow = currentLocalDate().plus(1, DateTimeUnit.DAY)
            Picker(start = null, latest = tomorrow.plus(1, DateTimeUnit.YEAR))
        }
        compose.waitForIdle()
        tap(tomorrow)
        assertEquals(listOf<Pair<String?, String?>>(tomorrow.toString() to null), picked)
    }

    /** A day's click waits out a second tap, so the action is called instead of a touch. */
    private fun tap(date: LocalDate) {
        compose.onNodeWithContentDescription(name(date)).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    @Test
    fun aShortcutPicksItsDays() {
        val first = LocalDate(2024, 3, 4)
        val last = LocalDate(2024, 3, 10)
        compose.setContent { Picker(null, latest = null, shortcuts = listOf(DateShortcut("That week", first, last))) }
        compose.onNodeWithText("That week").assertHeightIsEqualTo(Sizes.touchTarget).performClick()
        assertEquals(listOf<Pair<String?, String?>>(first.toString() to last.toString()), picked)
    }

    @Test
    fun theRangeIsReadAsOneLine() {
        compose.setContent { Picker("2024-03-04", latest = null) }
        compose.onNodeWithText("2024-03-04 → Choose an end date").assertIsDisplayed()
    }

    @Test
    fun aDayIsNamedWithItsWeekdayAndMonth() {
        compose.setContent { Picker("2024-03-04", latest = LocalDate(2024, 3, 6)) }
        compose.onNodeWithContentDescription("Monday, 2024").assertDoesNotExist()
        compose.onNodeWithContentDescription(name(LocalDate(2024, 3, 4))).assertIsDisplayed()
        assertTrue(name(LocalDate(2024, 3, 4)).startsWith("Monday, ") && "March" in name(LocalDate(2024, 3, 4)))
    }

    @Test
    fun noShortcutOrActionReachesPastTheLatestDay() {
        compose.setContent { Picker("2024-03-04", latest = LocalDate(2024, 3, 6)) }
        listOf("Today", "Last 7 days", "Last 30 days").forEach { compose.onNodeWithText(it).assertDoesNotExist() }
        compose
            .onNodeWithContentDescription(name(LocalDate(2024, 3, 5)))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CustomActions))
    }

    private fun name(date: LocalDate) =
        DateFormatter(DateFormatPreference.YearMonthDayDashes).formatLongDay(date, withYear = true)

    @Composable
    private fun Picker(
        start: String?,
        latest: LocalDate?,
        shortcuts: List<DateShortcut>? = null,
    ) {
        Box(Modifier.fillMaxSize()) {
            PageText {
                val formatter = DateFormatter(DateFormatPreference.YearMonthDayDashes)
                DateRangePicker(start, null, formatter, latest = latest, shortcuts = shortcuts) { first, end ->
                    picked += first to end
                }
            }
        }
    }
}
