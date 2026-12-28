package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class LoadingRowsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rows() =
        compose.screenshot("loading_rows") {
            OnPage { LoadingRows() }
        }

    @Test
    fun rowsOnBlack() =
        compose.screenshot("loading_rows_black", palette = ThemeChoice(ThemeBase.Black).palette) {
            OnPage { LoadingRows() }
        }
}
