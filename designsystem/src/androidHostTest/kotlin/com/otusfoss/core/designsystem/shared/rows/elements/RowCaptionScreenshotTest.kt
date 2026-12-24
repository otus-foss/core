package com.otusfoss.core.designsystem.shared.rows.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RowCaptionScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun captions() =
        compose.screenshot("row_captions") {
            Column(Modifier.width(300.dp)) {
                RowCaption("Recent mail")
                ListCaption("A")
            }
        }
}
