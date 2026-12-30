package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun unselected() = compose.screenshot("chip_unselected") { Chip("Inbox", {}) }

    @Test
    fun selectedWithDetail() =
        compose.screenshot("chip_selected_detail") {
            Chip(ChipLabel("Work", detail = "3"), {}, selected = true)
        }

    /** On the page a quiet chip at rest has a fill; on a surface it has none, so the gray one stands out. */
    @Test
    fun quiet() =
        compose.screenshot("chip_quiet") {
            Column {
                OnPage { QuietChips() }
                OnPage(surface = OtusColors.bgDark) { QuietChips() }
            }
        }

    @Test
    fun disabled() = compose.screenshot("chip_disabled") { Chip("Inbox", {}, enabled = false) }
}

@Composable
private fun QuietChips() {
    Row {
        Chip("All", {}, selected = true, look = ChipLook.Quiet)
        Chip("Work", {}, look = ChipLook.Quiet)
    }
}
