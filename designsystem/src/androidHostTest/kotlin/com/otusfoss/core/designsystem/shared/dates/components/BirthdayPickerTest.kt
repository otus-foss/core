package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class BirthdayPickerTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aYearOlderThanTheWheelsUsualRangeIsKept() {
        assertEquals(YearlyDate(3, 15, 1900), confirmedUntouched(YearlyDate(3, 15, 1900)))
    }

    @Test
    fun aFutureYearIsKept() {
        assertEquals(YearlyDate(3, 15, 2999), confirmedUntouched(YearlyDate(3, 15, 2999)))
    }

    @Test
    fun removeClearsTheDateWithoutConfirmingIt() {
        var removed = false
        var confirmed: YearlyDate? = null
        compose.setContent {
            WithBackDispatcher {
                BirthdayPicker(YearlyDate(3, 15, 1990), {}, { confirmed = it }, onRemove = { removed = true })
            }
        }
        compose.onNodeWithText("Remove").performClick()
        compose.waitForIdle()
        assertTrue(removed)
        assertNull(confirmed)
    }

    private fun confirmedUntouched(initial: YearlyDate): YearlyDate? {
        var confirmed: YearlyDate? = null
        compose.setContent {
            WithBackDispatcher { BirthdayPicker(initial, onDismiss = {}, onConfirm = { confirmed = it }) }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()
        return confirmed
    }
}
