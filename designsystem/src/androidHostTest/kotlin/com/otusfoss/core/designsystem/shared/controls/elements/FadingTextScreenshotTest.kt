package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** Text that does not fit fades where it is cut, which over several lines is the end of the last one. */
@RunWith(RobolectricTestRunner::class)
class FadingTextScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun oneLine() = shot("fading_text_line", "Exhibition walkthrough with everyone", maxLines = 1)

    @Test
    fun severalLines() = shot("fading_text_lines", "Exhibition walkthrough with everyone at the gallery", maxLines = 2)

    @Test
    fun severalLinesRightToLeft() =
        shot(
            "fading_text_lines_rtl",
            "سيرة المعرض مع الجميع في صالة العرض الغربية ومع كل الضيوف والزملاء",
            maxLines = 2,
            LayoutDirection.Rtl,
        )

    private fun shot(
        name: String,
        text: String,
        maxLines: Int,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = compose.screenshot(name) {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            FadingText(text, Modifier.width(160.dp), OtusColors.text1, TypeScale.body, maxLines = maxLines)
        }
    }
}
