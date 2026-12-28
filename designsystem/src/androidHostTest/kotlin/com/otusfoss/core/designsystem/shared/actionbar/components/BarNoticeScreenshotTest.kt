package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.resources.symbol_hourglass_empty
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class BarNoticeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun dark() = compose.screenshot("bar_notice", content = strips)

    @Test
    fun light() =
        compose.screenshot("bar_notice_light", palette = ThemeChoice(ThemeBase.Light).palette, content = strips)

    @Test
    fun wrapping() =
        compose.screenshot("bar_notice_wrapping") {
            Column(Modifier.width(336.dp)) {
                BarNotice(
                    Res.drawable.symbol_error,
                    "This repeat can't be saved again",
                    "Change repeat",
                    {},
                    wraps = true,
                )
            }
        }

    /** Notices and summaries, each with a short text and one that fades out before the end. */
    private val strips: @Composable () -> Unit = {
        Column(Modifier.width(388.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BarNotice(Res.drawable.symbol_error, "Budget.xlsx couldn't upload", "Retry", {})
            BarNotice(
                Res.drawable.symbol_error,
                "Recording of the whole meeting on Thursday.mov is too large",
                "Remove",
                {},
            )
            BarSummary(Res.drawable.symbol_attach_file, "3 files, reminds Mon Nov 9", {})
            BarSummary(Res.drawable.symbol_hourglass_empty, "Reminds Wednesday 21 October 2026 if no reply comes", {})
        }
    }
}
