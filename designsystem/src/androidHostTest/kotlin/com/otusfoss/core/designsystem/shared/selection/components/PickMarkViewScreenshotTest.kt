package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PickMarkViewScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // One row per look: radio, checkbox, check circle, check, card checkbox; unchosen then chosen.
    // A single-choice card draws nothing, so it is left out.
    @Test
    fun marks() =
        compose.screenshot("pick_mark_view") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                looks.forEach { (multiple, style) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PickMarkView(PickMark(selected = false, multiple, style))
                        PickMarkView(PickMark(selected = true, multiple, style))
                    }
                }
            }
        }

    private val looks =
        listOf(
            false to PickStyle.Mark,
            true to PickStyle.Mark,
            false to PickStyle.CheckCircle,
            false to PickStyle.Check,
            true to PickStyle.Card,
        )
}
