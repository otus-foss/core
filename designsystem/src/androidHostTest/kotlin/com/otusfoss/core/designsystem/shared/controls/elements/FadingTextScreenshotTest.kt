package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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

/**
 * A line that does not fit keeps its start and fades where it is cut: English on the right, Hebrew
 * on the left, in a left-to-right layout above and a right-to-left one below. Lines that fit, the
 * last two of each block, fade nowhere.
 */
@RunWith(RobolectricTestRunner::class)
class FadingTextScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val lines =
        listOf(
            "Invoice for January from the water works",
            "תשלום החשבון השנתי של המים והחשמל לדירה",
            "Invoice 1042",
            "חשבון 1042",
        )

    @Test
    fun cutEdge() =
        compose.screenshot("fading_text") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(LayoutDirection.Ltr, LayoutDirection.Rtl).forEach { direction ->
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        Column(Modifier.width(200.dp)) {
                            lines.forEach { FadingText(it, Modifier, OtusColors.text1, TypeScale.body) }
                        }
                    }
                }
            }
        }
}
