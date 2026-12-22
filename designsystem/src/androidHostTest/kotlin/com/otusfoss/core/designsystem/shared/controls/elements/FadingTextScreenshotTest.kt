package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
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
 * A text that does not fit keeps its start and fades where it is cut: English on the right, Hebrew
 * on the left, in a left-to-right layout above and a right-to-left one below. Its first letters
 * decide, so words of the other script inside it change nothing. Lines that fit fade nowhere.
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
            "482 913",
        )
    private val mixed =
        listOf(
            "חשבון חדש Invoice 1042 from the water works",
            "Invoice from Birken Energy and Water AG חשבון חדש",
            "2 changes not synced yet since yesterday",
            "\"Invoice for January\" from the water works",
        )

    @Test
    fun cutEdge() = compose.screenshot("fading_text") { Lines(lines) }

    @Test
    fun mixedScripts() = compose.screenshot("fading_text_mixed") { Lines(mixed) }

    /** Only the last line fades, at the end of its words, also an English line that ends a Hebrew text. */
    @Test
    fun twoLines() = compose.screenshot("fading_text_two_lines") { Lines(lines.take(2) + mixed, maxLines = 2) }

    @Composable
    private fun Lines(
        texts: List<String>,
        maxLines: Int = 1,
    ) = Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(LayoutDirection.Ltr, LayoutDirection.Rtl).forEach { direction ->
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Column(Modifier.width(if (maxLines == 1) 200.dp else 120.dp)) {
                    texts.forEach { FadingText(it, Modifier, OtusColors.text1, TypeScale.body, maxLines = maxLines) }
                }
            }
        }
    }
}
