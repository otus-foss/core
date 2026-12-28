package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-mdpi")
class TimeGridTest {
    @get:Rule val compose = createComposeRule()

    private val wednesday = DemoGrid.wednesday
    private val early = meeting("Night train", "02:00", "03:00")
    private val late = meeting("Night owl", "22:00", "23:00")
    private val opened = mutableListOf<String>()
    private val held = mutableListOf<LocalDateTime>()
    private val scroll = ScrollState(0)

    @Test
    fun aTapOnABlockOpensIt() {
        show(listOf(early))
        compose.onNodeWithContentDescription(early.description).performTouchInput { click() }
        assertEquals(listOf(early.id), opened)
        assertEquals(emptyList(), held)
    }

    @Test
    fun aTapOnAWholeDayBlockOpensIt() {
        val fair = DemoGrid.wholeDays("Fair", FolderColor.Teal, wednesday, until = LocalDate(2026, 10, 15))
        show(listOf(fair))
        compose.onNodeWithContentDescription(fair.description).performTouchInput { click() }
        assertEquals(listOf(fair.id), opened)
    }

    @Test
    fun holdingEmptyTimeGivesTheQuarterHourUnderTheFinger() {
        show(listOf(early))
        compose.onRoot().performTouchInput { longClick(Offset(200f, yOf(5, 40))) }
        assertEquals(listOf(DemoGrid.at("05:30")), held)
    }

    @Test
    fun holdingABlockDoesNotHoldTheTimeUnderIt() {
        show(listOf(early))
        compose.onNodeWithContentDescription(early.description).performTouchInput { longClick() }
        assertEquals(emptyList(), held)
    }

    @Test
    fun holdingABlockOffersItsActions() {
        val fair = DemoGrid.wholeDays("Fair", FolderColor.Teal, wednesday, until = LocalDate(2026, 10, 15))
        val deleted = mutableListOf<String>()
        show(listOf(fair, early)) { id -> listOf(UiAction("Delete") { deleted += id }) }
        listOf(early, fair).forEach { block ->
            compose.onNodeWithContentDescription(block.description).performTouchInput { longClick() }
            compose.onNodeWithText("Delete").performClick()
        }
        assertEquals(listOf(early.id, fair.id), deleted)
        assertEquals(emptyList(), opened)
        assertEquals(emptyList(), held)
    }

    @Test
    fun aDragScrollsTheHoursAndNeitherOpensNorHolds() {
        show(listOf(early))
        compose.onNodeWithContentDescription(early.description).performTouchInput { swipeUp() }
        compose.runOnIdle { assertTrue(scroll.value > 0) }
        assertEquals(emptyList(), opened)
        assertEquals(emptyList(), held)
    }

    @Test
    fun aBlockIsAButtonThatOpens() {
        show(listOf(early))
        compose
            .onNodeWithContentDescription(early.description)
            .assertHasClickAction()
            .assert(hasClickLabel("Open"))
            .performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(early.id), opened)
    }

    @Test
    fun blocksAndTheFreeTimeBetweenThemAreReadInOrderOfTime() {
        // Last in time but first in the list.
        val dinner = meeting("Dinner", "06:00", "07:00")
        show(listOf(dinner, early))
        val read =
            compose
                .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TraversalIndex))
                .fetchSemanticsNodes()
                .sortedBy { it.config[SemanticsProperties.TraversalIndex] }
                .map { it.config[SemanticsProperties.ContentDescription].single() }
        val expected =
            listOf("Free until 02:00", early.description, "Free, 03:00 to 06:00", dinner.description, "Free from 07:00")
        assertEquals(expected, read)
    }

    @Test
    fun theTimeOfAnInvitationThatIsNotBusyIsReadAsFree() {
        val invitation = meeting("Lunch talk", "09:00", "10:00").copy(declined = true, busy = false)
        show(listOf(meeting("Standup", "08:00", "09:00"), invitation, meeting("Review", "10:00", "11:00")))
        compose.onNodeWithContentDescription("Free, 09:00 to 10:00").assert(hasClickLabel("New event"))
        compose.onNodeWithContentDescription("${invitation.description}, declined").assertHasClickAction()
    }

    @Test
    fun manyWholeDaysLeaveTheHoursInSight() = assertLunchShowsBelowFourFairs(contentPadding = PaddingValues())

    @Test
    fun inAWindowTooLowForBothTheWholeDaysScrollWithTheHours() =
        assertLunchShowsBelowFourFairs(contentPadding = PaddingValues(bottom = 100.dp))

    private fun assertLunchShowsBelowFourFairs(contentPadding: PaddingValues) {
        val fairs =
            (1..4).map { DemoGrid.wholeDays("Fair $it", FolderColor.Teal, wednesday, until = LocalDate(2026, 10, 15)) }
        val lunch = meeting("Lunch", "13:00", "14:00")
        compose.setContent {
            val days = DemoGrid.threeDays
            val size = Modifier.requiredSize(412.dp, 180.dp)
            TimeGrid(days, fairs + lunch, wednesday, scroll, {}, {}, size, contentPadding = contentPadding)
        }
        val shown = compose.onNodeWithContentDescription(lunch.description).performScrollTo().fetchSemanticsNode()
        assertTrue(shown.boundsInRoot.height >= Sizes.touchTarget.value, "${shown.boundsInRoot}")
    }

    @Test
    fun aScreenReaderCanStartAnEventInFreeTime() {
        show(listOf(early))
        compose
            .onNodeWithContentDescription("Free from 03:00")
            .assert(hasClickLabel("New event"))
            .performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(DemoGrid.at("09:00")), held)
    }

    @Test
    fun withSeveralDaysEachColumnAndLabelIsAHeading() {
        show(emptyList(), DemoGrid.threeDays)
        compose.onNodeWithContentDescription("Thursday 15").assert(isHeading())
        compose.onNodeWithContentDescription("Wed 14, today").assert(isHeading())
    }

    @Test
    fun inAPagerASidewaysSwipePagesAndAnUpwardOneScrolls() {
        lateinit var pager: PagerState
        compose.setContent {
            pager = rememberPagerState { 3 }
            HorizontalPager(pager) { Grid(listOf(early), listOf(wednesday)) }
        }
        compose.onNodeWithContentDescription(early.description).performTouchInput { swipeUp() }
        val scrolled = compose.runOnIdle { scroll.value }
        compose.runOnIdle { assertEquals(0, pager.currentPage) }
        compose.onRoot().performTouchInput { swipeLeft() }
        compose.runOnIdle {
            assertEquals(1, pager.currentPage)
            assertEquals(scrolled, scroll.value)
        }
        assertTrue(scrolled > 0)
    }

    @Test
    fun pagingAtTheEndOfTheDayKeepsTheHourPastAPageWithLessRoom() {
        val before = pageFromTheEndOfADayWithAWholeDayRow()
        compose.onRoot().performTouchInput { swipeRight() }
        assertEquals(before, lateTop())
    }

    @Test
    fun scrollingOnThePageWithLessRoomMovesTheOtherPagesToo() {
        val before = pageFromTheEndOfADayWithAWholeDayRow()
        compose.onRoot().performTouchInput { swipeDown(startY = centerY, endY = centerY + 300f) }
        val chosen = compose.runOnIdle { scroll.value }
        compose.onRoot().performTouchInput { swipeRight() }
        compose.runOnIdle { assertEquals(chosen, scroll.value) }
        assertTrue(lateTop() > before)
    }

    /**
     * Shows Wednesday, which has a whole-day row, scrolls it to the end of the day, and pages on to
     * Thursday, which has none. Gives where Wednesday's late event stood.
     */
    private fun pageFromTheEndOfADayWithAWholeDayRow(): Float {
        val fair = DemoGrid.wholeDays("Fair", FolderColor.Teal, wednesday, until = LocalDate(2026, 10, 15))
        lateinit var pager: PagerState
        compose.setContent {
            pager = rememberPagerState { 2 }
            HorizontalPager(pager) { Grid(listOf(late, fair), listOf(DemoGrid.threeDays[it])) }
        }
        repeat(SWIPES_TO_THE_END) { compose.onRoot().performTouchInput { swipeUp() } }
        val top = lateTop()
        compose.onRoot().performTouchInput { swipeLeft() }
        compose.runOnIdle { assertEquals(1, pager.currentPage) }
        return top
    }

    private fun lateTop(): Float {
        compose.waitForIdle()
        return compose
            .onNodeWithContentDescription(late.description)
            .fetchSemanticsNode()
            .positionInRoot.y
    }

    @Test
    fun aProposedBlockIsReadAsProposed() {
        val offer = DemoGrid.event("Offer", null, FolderColor.Blue, wednesday, "09:00", "10:00", proposed = true)
        show(listOf(offer))
        compose.onNodeWithContentDescription("${offer.description}, proposed").assertHasClickAction()
    }

    @Test
    fun atLargeTextBlocksThatWouldCutATitleStandSideBySide() {
        val walk = meeting("Walkthrough", "11:00", "12:00")
        val call = meeting("Call", "11:15", "11:55")
        compose.setContent {
            val large = Density(LocalDensity.current.density, fontScale = 2f)
            CompositionLocalProvider(LocalDensity provides large) { Grid(listOf(walk, call), DemoGrid.threeDays) }
        }
        val first = compose.onNodeWithContentDescription(walk.description).fetchSemanticsNode()
        val later = compose.onNodeWithContentDescription(call.description).fetchSemanticsNode()
        assertTrue(later.positionInRoot.x >= first.positionInRoot.x + first.size.width)
    }

    @Test
    fun theScrollStateOpensWithTheGivenTimeAtTheTop() {
        lateinit var opening: ScrollState
        compose.setContent { opening = rememberTimeGridScroll(LocalTime(8, 0)) }
        compose.runOnIdle { assertEquals(minutesHigh(8 * MINUTES_PER_HOUR).value.toInt(), opening.value) }
    }

    private fun show(
        blocks: List<GridBlock>,
        days: List<LocalDate> = listOf(wednesday),
        actions: (id: String) -> List<UiAction> = { emptyList() },
    ) = compose.setContent { Grid(blocks, days, actions) }

    @Composable
    private fun Grid(
        blocks: List<GridBlock>,
        days: List<LocalDate>,
        actions: (id: String) -> List<UiAction> = { emptyList() },
    ) = TimeGrid(days, blocks, wednesday, scroll, { opened += it }, { held += it }, blockActions = actions)

    private companion object {
        /** More than enough swipes to reach midnight from the start of the day. */
        const val SWIPES_TO_THE_END = 6
    }
}
