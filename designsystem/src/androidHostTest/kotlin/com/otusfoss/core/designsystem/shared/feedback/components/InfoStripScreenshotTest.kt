package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_newspaper
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class InfoStripScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun strip() =
        compose.screenshot("info_strip") {
            InfoStrip(
                Res.drawable.symbol_newspaper,
                "Sentry weekly digest",
                "Mailing list",
                UiAction("Archive 23", Res.drawable.symbol_archive) {},
            )
        }
}
