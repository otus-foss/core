package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** The details of an event, with values that can be changed there. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class DetailRowsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun anEventsDetails() = compose.screenshot("detail_rows") { Details() }

    @Test
    fun anEventsDetailsLight() =
        compose.screenshot("detail_rows_light", palette = ThemeChoice(ThemeBase.Light).palette) { Details() }

    @Test
    fun rowsGrowWithLargeText() = compose.screenshot("detail_rows_large_text") { Details(textScale = 2f) }

    @Composable
    private fun Details(textScale: Float = 1f) =
        OnPage(width = 396.dp, textScale = textScale) {
            DetailRows(
                listOf(
                    DetailLine("Date", "Wednesday, 14 October 2026"),
                    DetailLine("Time", "11:00 to 12:00"),
                    DetailLine("Location", "West Gallery, Room 2, behind the loading dock at Hinterhofstrasse 112"),
                    DetailLine("Repeat") { ValueButton("Never", "Repeat, never", {}) },
                    DetailLine("Reminder") { ValueButton("15 minutes before", "Reminder, 15 minutes before", {}) },
                ),
                Modifier.padding(horizontal = 8.dp),
            )
        }
}
