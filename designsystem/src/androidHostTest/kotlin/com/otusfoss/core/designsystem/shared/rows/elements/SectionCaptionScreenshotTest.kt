package com.otusfoss.core.designsystem.shared.rows.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SectionCaptionScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun captions() =
        compose.screenshot("section_caption") {
            Column(Modifier.width(300.dp)) {
                SectionCaption("Pinned")
                SectionCaption("Folders") {
                    IconButton("New folder", {}, look = IconButtonLook.Bare) { Symbol(Res.drawable.symbol_add) }
                }
                SectionCaption("Folders shared with you by the analytical engine team")
            }
        }
}
