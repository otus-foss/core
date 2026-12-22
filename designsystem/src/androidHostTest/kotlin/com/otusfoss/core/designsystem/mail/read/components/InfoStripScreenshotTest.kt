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
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.InfoStrip
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** A strip that takes taps, one for something that is over, and one whose texts do not fit. */
@RunWith(RobolectricTestRunner::class)
class InfoStripScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val open = UiAction("Show the date") {}

    @Test
    fun states() = compose.screenshot("info_strip_states") { States() }

    @Test
    fun statesLight() =
        compose.screenshot("info_strip_states_light", palette = ThemeChoice(ThemeBase.Light).palette) { States() }

    @Test
    fun statesBlack() =
        compose.screenshot("info_strip_states_black", palette = ThemeChoice(ThemeBase.Black).palette) { States() }

    /** The longest words Mail puts in strips stay whole on a 360 dp phone, as the button makes room. */
    @Test
    fun dates() = compose.screenshot("info_strip_dates") { Dates() }

    @Test
    fun largeText() =
        compose.screenshot("info_strip_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                States()
            }
        }

    @Test
    fun datesLargeText() =
        compose.screenshot("info_strip_dates_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Dates()
            }
        }

    /** English cut at its end on the right, and Hebrew cut at its end on the left. */
    @Test
    fun rightToLeft() =
        compose.screenshot("info_strip_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    States()
                    InfoStrip(
                        Res.drawable.symbol_event,
                        "תשלום החשבון השנתי של המים והחשמל לדירה",
                        "תזכורת תישלח יום לפני המועד האחרון לתשלום",
                        UiAction("Remind me", Res.drawable.symbol_notifications) {},
                        open = open,
                    )
                }
            }
        }

    @Composable
    private fun States() {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoStrip(
                Res.drawable.symbol_key,
                "482 913",
                "Valid until 14:32",
                UiAction("Copy", Res.drawable.symbol_content_copy) {},
                open = open,
            )
            InfoStrip(
                Res.drawable.symbol_key,
                "482 913",
                "Expired at 14:32",
                UiAction("Delete", Res.drawable.symbol_delete) {},
                quiet = true,
            )
            InfoStrip(
                Res.drawable.symbol_event,
                "Trial ends Mon 1 Feb, then billed every month",
                "Reminds you Thu 28 Jan, 8:00, the day before",
                UiAction("Remind me", Res.drawable.symbol_notifications) {},
                open = open,
            )
        }
    }

    @Composable
    private fun Dates() {
        val remind = UiAction("Remind me", Res.drawable.symbol_notifications) {}
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoStrip(
                Res.drawable.symbol_event,
                "Fri 12 Mar, 20:00",
                "Tomorrow",
                UiAction("Add to calendar", Res.drawable.symbol_event) {},
                open = open,
            )
            InfoStrip(Res.drawable.symbol_event, "Trial ends Mon 1 Feb", "In 8 days", remind, open = open)
            InfoStrip(
                Res.drawable.symbol_event,
                "Due Fri 29 Jan",
                "Reminds you Thu 28 Jan, 8:00",
                UiAction("Change", Res.drawable.symbol_notifications) {},
                open = open,
            )
        }
    }
}
