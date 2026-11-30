package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_schedule_send
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class BarNoticeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** A short notice, and one whose text ends in an ellipsis before the button. */
    @Test
    fun shortAndLong() =
        compose.screenshot("bar_notice") {
            Column(Modifier.width(344.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BarNotice(Res.drawable.symbol_schedule_send, "Scheduled for Mon 19 Oct, 8:00", "Change", {})
                BarNotice(
                    Res.drawable.symbol_schedule_send,
                    "Scheduled for Wednesday 21 October 2026 at 8:00 in the morning",
                    "Change",
                    {},
                )
            }
        }
}
