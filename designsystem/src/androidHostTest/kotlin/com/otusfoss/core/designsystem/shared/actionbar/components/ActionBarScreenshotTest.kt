package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.resources.symbol_send
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ActionBarScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun disabledActions() =
        compose.screenshot("action_bar_disabled") {
            ActionBar(
                BarAction(UiAction("Send", Res.drawable.symbol_send, enabled = false) {}),
                secondary = listOf(BarAction(UiAction("Delete", Res.drawable.symbol_delete, enabled = false) {})),
            )
        }
}
