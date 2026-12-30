package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import org.jetbrains.compose.resources.DrawableResource
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** Whole items: ones that take taps, one for something that is over, and ones with little room. */
@RunWith(RobolectricTestRunner::class)
class MailItemScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun states() = compose.screenshot("mail_item_states") { States() }

    @Test
    fun statesLight() =
        compose.screenshot("mail_item_states_light", palette = ThemeChoice(ThemeBase.Light).palette) { States() }

    @Test
    fun statesBlack() =
        compose.screenshot("mail_item_states_black", palette = ThemeChoice(ThemeBase.Black).palette) { States() }

    /** The longest words Mail puts in these items stay whole on a 360 dp phone. */
    @Test
    fun dates() = compose.screenshot("mail_item_dates") { Dates() }

    @Test
    fun statesLargeText() = compose.screenshot("mail_item_states_large_text") { LargeText { States() } }

    @Test
    @Config(qualifiers = "+h1200dp")
    fun datesLargeText() = compose.screenshot("mail_item_dates_large_text") { LargeText { Dates() } }

    /** English cut at its end on the right, and Hebrew cut at its end on the left. */
    @Test
    fun rightToLeft() =
        compose.screenshot("mail_item_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Items {
                    CodeAndEndless()
                    Item(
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
    private fun States() = Items { CodeAndEndless() }

    @Composable
    private fun CodeAndEndless() {
        Item(Res.drawable.symbol_key, "482 913", "Valid until 14:32", "Copy")
        Item(Res.drawable.symbol_key, "482 913", "Expired at 14:32", "Delete", quiet = true)
        Item(
            Res.drawable.symbol_event,
            "Trial ends Mon 1 Feb, then billed every month",
            "Reminds you Thu 28 Jan, 8:00, the day before",
            "Remind me",
        )
    }

    @Composable
    private fun Dates() =
        Items {
            Item(Res.drawable.symbol_event, "Fri 12 Mar, 20:00", "Tomorrow", "Add to calendar")
            Item(Res.drawable.symbol_event, "Fri 12 Mar, 20:00", "In your calendar", step = null)
            Item(Res.drawable.symbol_event, "Trial ends Mon 1 Feb", "In 8 days", "Remind me")
            Item(Res.drawable.symbol_event, "Due Fri 29 Jan", "In 5 days", "Remind me")
            Item(Res.drawable.symbol_event, "Due Fri 29 Jan", "Reminds you Thu 28 Jan, 8:00", "Change")
            Item(Res.drawable.symbol_event, "Due Fri 29 Jan", "Reminds you Wed 26 Jan 2028, 23:55", "Change")
        }

    @Composable
    private fun Item(
        icon: DrawableResource,
        title: String,
        detail: String,
        step: String?,
        quiet: Boolean = false,
    ) = MailCard {
        MailItem(
            icon,
            title,
            detail = detail,
            action = step?.let { UiAction(it) {} },
            whole = true,
            quiet = quiet,
            onClickLabel = "Show the date",
            onClick = {},
        )
    }

    @Composable
    private fun Items(items: @Composable () -> Unit) =
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) { items() }
}
