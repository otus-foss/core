package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.jetbrains.compose.resources.DrawableResource
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** Lines with a whole title: ones that take taps, one for something that is over, and ones with little room. */
@RunWith(RobolectricTestRunner::class)
class ContextLineScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun states() = compose.screenshot("context_line_states") { States() }

    @Test
    fun statesLight() =
        compose.screenshot("context_line_states_light", palette = ThemeChoice(ThemeBase.Light).palette) { States() }

    @Test
    fun statesBlack() =
        compose.screenshot("context_line_states_black", palette = ThemeChoice(ThemeBase.Black).palette) { States() }

    /** The longest words Mail puts in these lines stay whole on a 360 dp phone. */
    @Test
    fun dates() = compose.screenshot("context_line_dates") { Dates() }

    @Test
    fun statesLargeText() = compose.screenshot("context_line_states_large_text") { LargeText { States() } }

    @Test
    @Config(qualifiers = "+h800dp")
    fun datesLargeText() = compose.screenshot("context_line_dates_large_text") { LargeText { Dates() } }

    /** English cut at its end on the right, and Hebrew cut at its end on the left. */
    @Test
    fun rightToLeft() =
        compose.screenshot("context_line_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ContextLines {
                    CodeAndEndless()
                    Line(
                        Res.drawable.symbol_event,
                        "תשלום החשבון השנתי של המים והחשמל לדירה",
                        "תזכורת תישלח יום לפני המועד האחרון לתשלום",
                        "Remind me",
                    )
                }
            }
        }

    @Composable
    private fun LargeText(content: @Composable () -> Unit) =
        CompositionLocalProvider(
            LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f),
            content = content,
        )

    @Composable
    private fun States() = ContextLines { CodeAndEndless() }

    @Composable
    private fun CodeAndEndless() {
        Line(Res.drawable.symbol_key, "482 913", "Valid until 14:32", "Copy")
        Line(Res.drawable.symbol_key, "482 913", "Expired at 14:32", "Delete", quiet = true)
        Line(
            Res.drawable.symbol_event,
            "Trial ends Mon 1 Feb, then billed every month",
            "Reminds you Thu 28 Jan, 8:00, the day before",
            "Remind me",
        )
    }

    @Composable
    private fun Dates() =
        ContextLines {
            Line(Res.drawable.symbol_event, "Fri 12 Mar, 20:00", "Tomorrow", "Add to calendar")
            Line(Res.drawable.symbol_event, "Fri 12 Mar, 20:00", "In your calendar", step = null)
            Line(Res.drawable.symbol_event, "Trial ends Mon 1 Feb", "In 8 days", "Remind me")
            Line(Res.drawable.symbol_event, "Due Fri 29 Jan", "In 5 days", "Remind me")
            Line(Res.drawable.symbol_event, "Due Fri 29 Jan", "Reminds you Thu 28 Jan, 8:00", "Change")
            Line(Res.drawable.symbol_event, "Due Fri 29 Jan", "Reminds you Wed 26 Jan 2028, 23:55", "Change")
        }

    @Composable
    private fun Line(
        icon: DrawableResource,
        title: String,
        detail: String,
        step: String?,
        quiet: Boolean = false,
    ) = ContextLine(
        icon,
        title,
        detail = detail,
        action = step?.let { UiAction(it) {} },
        wholeTitle = true,
        quiet = quiet,
        onClickLabel = "Show the date",
        onClick = {},
    )
}
