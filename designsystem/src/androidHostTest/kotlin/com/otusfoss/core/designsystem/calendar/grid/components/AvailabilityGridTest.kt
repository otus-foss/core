package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-mdpi")
class AvailabilityGridTest {
    @get:Rule val compose = createComposeRule()

    private val scroll = ScrollState(0)
    private val outline = mutableStateOf(DemoGrid.at("02:00")..DemoGrid.at("03:00"))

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
    fun peopleHeadTheirColumnsAndTheirBlocksAreNotButtons() {
        show()
        compose.onNodeWithContentDescription("Nina").assert(isHeading())
        compose.onNodeWithContentDescription("Busy, 09:00 to 10:00").assertHasNoClickAction()
    }

    private fun show() =
        compose.setContent {
            AvailabilityGrid(DemoGrid.wednesday, DemoGrid.people, scroll, outline = outline.value)
        }
}
