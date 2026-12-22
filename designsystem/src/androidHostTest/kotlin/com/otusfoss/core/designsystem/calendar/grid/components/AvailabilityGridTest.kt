package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-mdpi")
class AvailabilityGridTest {
    @get:Rule val compose = createComposeRule()

    private val scroll = ScrollState(0)
    private val outline = mutableStateOf(DemoGrid.at("02:00")..DemoGrid.at("03:00"))
    private val covered = mutableStateOf(0.dp)

    @Test
    fun anOutlineInViewLeavesTheHoursWhereTheyAre() {
        show()
        compose.runOnIdle { assertEquals(0, scroll.value) }
    }

    @Test
    fun anOutlineMovedOutOfSightIsScrolledToWithAnHourAboveIt() {
        show()
        compose.runOnIdle { outline.value = DemoGrid.at("15:00")..DemoGrid.at("16:00") }
        compose.runOnIdle { assertEquals(yOf(14).toInt(), scroll.value) }
    }

    @Test
    fun aLowViewKeepsTheWholeOutlineAboveWhatComesToCoverIt() {
        outline.value = DemoGrid.at("09:30")..DemoGrid.at("10:15")
        show(Modifier.height(LOW_VIEW))
        // A bar is measured after the first layout, so what it covers arrives late.
        compose.runOnIdle { covered.value = COVERED }
        compose.runOnIdle {
            assertTrue(yOf(9, 30) >= scroll.value)
            assertTrue(yOf(10, 15) <= scroll.value + scroll.viewportSize - COVERED.value)
        }
    }

    @Test
    fun anOutlineTallerThanTheViewIsScrolledToItsStart() {
        outline.value = DemoGrid.at("09:00")..DemoGrid.at("12:00")
        covered.value = COVERED
        show(Modifier.height(LOW_VIEW))
        compose.runOnIdle { assertEquals((yOf(9) - TimeGridTokens.fade.value).toInt(), scroll.value) }
    }

    @Test
    fun peopleHeadTheirColumnsAndTheirBlocksAreNotButtons() {
        show()
        compose.onNodeWithContentDescription("Nina").assert(isHeading())
        compose.onNodeWithContentDescription("Busy, 09:00 to 10:00").assertHasNoClickAction()
    }

    private fun show(modifier: Modifier = Modifier) =
        compose.setContent {
            AvailabilityGrid(
                DemoGrid.wednesday,
                DemoGrid.people,
                scroll,
                modifier,
                outline = outline.value,
                contentPadding = PaddingValues(bottom = covered.value),
            )
        }

    private companion object {
        /** About the room a phone on its side leaves the hours, and what its button covers of it. */
        val LOW_VIEW = 220.dp
        val COVERED = 80.dp
    }
}
