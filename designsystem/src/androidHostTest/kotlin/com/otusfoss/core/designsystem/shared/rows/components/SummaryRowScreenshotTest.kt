package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.elements.Avatar
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SummaryRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withLeading() =
        compose.screenshot("summary_row_leading") {
            SummaryRow("Lunch on Friday?", "Mira Chen · 9:41") { Avatar("MC") }
        }

    @Test
    fun people() =
        compose.screenshot("summary_row_people") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryRow("2 messages", listOf(DemoPeople.mira, DemoPeople.tomas))
                with(DemoPeople) { SummaryRow("5 messages", listOf(mira, tomas, lena, sam, noor)) }
            }
        }
}
