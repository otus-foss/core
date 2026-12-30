package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.dateformat.shortName
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The month's name turns sideways like the pages under it, and the year only when it changes. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MonthNameTest {
    @get:Rule
    val compose = createComposeRule()
    private var month by mutableStateOf(YearMonth(2026, 6))
    private var yearly by mutableStateOf(false)
    private var space = 300.dp

    @Test
    fun aLaterMonthComesInFromTheEndBesideAStillYear() {
        show()
        turnTo(YearMonth(2026, 7))
        assertTrue(left("Jul") > 0.dp)
        assertTrue(left("Jun") < 0.dp)
        // The year only moves over for the other name's width.
        assertEquals(1, nodes("2026"))
        assertTrue(left("2026") in SLIGHTLY)
        settle()
        assertEquals(0.dp, left("Jul"))
        assertEquals(0, nodes("Jun"))
    }

    @Test
    fun anEarlierMonthComesInFromTheStart() {
        show()
        turnTo(YearMonth(2026, 5))
        assertTrue(left("May") < 0.dp)
        assertTrue(left("Jun") > 0.dp)
    }

    @Test
    fun aRightToLeftScreenTurnsTheOtherWay() {
        show(LayoutDirection.Rtl)
        val rest = left("Jun")
        turnTo(YearMonth(2026, 7))
        assertTrue(left("Jul") < rest)
        assertTrue(left("Jun") > rest)
    }

    @Test
    fun theYearTurnsAlongWhenItChanges() {
        month = YearMonth(2026, 12)
        show()
        turnTo(YearMonth(2027, 1))
        assertTrue(left("2026") < left("Jan"))
        assertTrue(left("2027") > right("Jan"))
        settle()
        assertEquals(0, nodes("2026") + nodes("Dec"))
        compose.onNodeWithTag(TAG).assertTextEquals("Jan 2027")
    }

    @Test
    fun theNameFadesOutInPlaceWhereOnlyTheYearShows() {
        show()
        val before = left("2026")
        change { yearly = true }
        assertEquals(0.dp, left("Jun"))
        assertTrue(left("2026") < before)
        settle()
        assertEquals(0.dp, left("2026"))
        assertEquals(0, nodes("Jun"))
        compose.onNodeWithTag(TAG).assertTextEquals("2026")
    }

    @Test
    fun turningBackMidwaySettlesOnTheFirstMonth() {
        month = YearMonth(2026, 12)
        show()
        turnTo(YearMonth(2027, 1))
        turnTo(YearMonth(2026, 12))
        settle()
        assertEquals(0.dp, left("Dec"))
        assertEquals(0, nodes("Jan") + nodes("2027"))
    }

    @Test
    fun everyMonthShowsItsShortNameHoweverMuchRoomThereIs() {
        show()
        Month.entries.forEach { each ->
            turnTo(YearMonth(2026, each))
            settle()
            compose.onNodeWithTag(TAG).assertTextEquals("${each.shortName} 2026")
        }
    }

    @Test
    fun aNarrowPlaceShrinksTheMonthAndYearAlike() {
        month = YearMonth(2026, 9)
        space = 80.dp
        show()
        compose.onNodeWithTag(TAG).assertTextEquals("Sep 2026")
        val height = height("Sep")
        assertEquals(height, height("2026"))
    }

    private fun show(direction: LayoutDirection = LayoutDirection.Ltr) {
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box { MonthName(month, space, panelTextStyle(), Modifier.testTag(TAG), yearly) }
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private fun turnTo(next: YearMonth) = change { month = next }

    /** Makes the [change] and stops shortly after, with the old and the new name in view. */
    private fun change(change: () -> Unit) {
        compose.runOnIdle(change)
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(64)
    }

    private fun settle() = compose.mainClock.advanceTimeBy(500)

    private fun node(text: String) =
        compose.onNode(hasText(text) and hasAnyAncestor(hasTestTag(TAG)), useUnmergedTree = true)

    private fun nodes(text: String): Int =
        compose
            .onAllNodes(hasText(text) and hasAnyAncestor(hasTestTag(TAG)), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .size

    private fun left(text: String): Dp = node(text).getUnclippedBoundsInRoot().left

    private fun height(text: String): Dp = with(node(text).getUnclippedBoundsInRoot()) { bottom - top }

    private fun right(text: String): Dp = node(text).getUnclippedBoundsInRoot().right

    private companion object {
        const val TAG = "Month"
        val SLIGHTLY = 20.dp..50.dp
    }
}
