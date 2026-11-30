package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.resources.symbol_schedule
import com.otusfoss.core.designsystem.resources.symbol_settings
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RowGroupScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun onSheet() = compose.screenshot("row_group") { Group(raised = false) }

    @Test
    fun raised() = compose.screenshot("row_group_raised") { Group(raised = true) }

    @Composable
    private fun Group(raised: Boolean) =
        RowGroup(
            listOf(
                { GroupRow(Res.drawable.symbol_schedule, "Snooze until", {}, value = "Mon 8:00") },
                { GroupRow(Res.drawable.symbol_folder, "Move to", {}, opens = true) },
                { GroupRow(Res.drawable.symbol_settings, "Rules", {}) },
            ),
            Modifier.width(320.dp),
            raised = raised,
        )
}
