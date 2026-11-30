package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ButtonPillScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** With a leading icon, plain, and on a raised fill. */
    @Test
    fun variants() =
        compose.screenshot("button_pill") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ButtonPill("Cc", {}, description = "Add Cc", leading = { Symbol(Res.drawable.symbol_add) })
                ButtonPill("Show all", {})
                ButtonPill("Retry", {}, fill = OtusColors.bgRegular)
            }
        }
}
