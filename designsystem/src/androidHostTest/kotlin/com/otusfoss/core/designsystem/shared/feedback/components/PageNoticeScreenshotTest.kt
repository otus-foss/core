package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_info
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PageNoticeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withAndWithoutAnAction() =
        compose.screenshot("page_notice") {
            OnPage {
                Column(verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap)) {
                    PageNotice(
                        Res.drawable.symbol_info,
                        "Low contrast: Accent outline on page. 1.3:1, needs 3:1. 1 more",
                        UiAction("Fix") {},
                    )
                    PageNotice(Res.drawable.symbol_info, "Synced a minute ago", action = null)
                }
            }
        }
}
