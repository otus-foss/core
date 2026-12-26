package com.otusfoss.core.designsystem.calendar.controls.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class CalendarChipTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aLabelAndAButton() = compose.screenshot("calendar_chips") { Chips() }

    @Test
    fun aLabelAndAButtonLight() =
        compose.screenshot("calendar_chips_light", palette = ThemeChoice(ThemeBase.Light).palette) { Chips() }

    @Test
    fun aLabelAndAButtonOnBlack() =
        compose.screenshot("calendar_chips_black", palette = ThemeChoice(ThemeBase.Black).palette) { Chips() }

    @Test
    fun chipsGrowWithLargeText() = compose.screenshot("calendar_chips_large_text") { Chips(textScale = 2f) }

    @Test
    fun onlyTheChipThatPicksIsAButton() {
        var picks = 0
        compose.setContent {
            OtusTheme {
                Row {
                    CalendarChip("Gallery", FolderColor.Teal)
                    CalendarChip("Work", FolderColor.Blue, onClick = { picks++ })
                }
            }
        }
        compose.onNodeWithContentDescription("Calendar: Gallery").assertHasNoClickAction()
        compose.onNodeWithContentDescription("Calendar: Work").assertHasClickAction().performClick()
        assertEquals(1, picks)
    }

    @Composable
    private fun Chips(textScale: Float = 1f) =
        OnPage(textScale = textScale) {
            Row(
                Modifier.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CalendarChip("Gallery", FolderColor.Teal)
                CalendarChip("Work", FolderColor.Blue, onClick = {})
            }
            Row(Modifier.padding(horizontal = 8.dp)) {
                CalendarChip("Exhibitions and fairs we share with the printers", FolderColor.Orange, onClick = {})
            }
        }
}
