package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.dateformat.DateFormatPreference
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.settings.presentation.DemoChangelog
import com.otusfoss.core.settings.presentation.components.LocalDateFormatter
import com.otusfoss.core.settings.screenshot.screenScreenshot
import kotlinx.coroutines.awaitCancellation
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** The changelog page with made-up lines, in the themes and layouts it has to fit. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChangelogScreenScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun otus() = shot("changelog")

    @Test
    fun light() = shot("changelog_light", ThemeChoice(ThemeBase.Light).palette)

    @Test
    fun black() = shot("changelog_black", ThemeChoice(ThemeBase.Black).palette)

    @Test
    fun largeText() = shot("changelog_large_text", textScale = LARGE_TEXT)

    @Test
    fun rightToLeft() = shot("changelog_rtl", direction = LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land-xhdpi")
    fun landscape() = shot("changelog_landscape")

    @Test
    fun loading() =
        shot("changelog_loading", read = { awaitCancellation() }) { mainClock.advanceTimeBy(LOADING_SHOWN_MILLIS) }

    private fun shot(
        name: String,
        palette: OtusPalette = OtusPalette.Otus,
        textScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
        read: suspend () -> String = { DemoChangelog.file },
        act: ComposeContentTestRule.() -> Unit = { waitUntilAtLeastOneExists(hasText("22 December 2026")) },
    ) = compose.screenScreenshot(name, act, palette) {
        CompositionLocalProvider(
            LocalDateFormatter provides DateFormatter(DateFormatPreference.DayMonthYearDots),
            LocalDensity provides Density(LocalDensity.current.density, textScale),
            LocalLayoutDirection provides direction,
        ) { ChangelogScreen(read, onBack = {}) }
    }

    private companion object {
        const val LARGE_TEXT = 2f
        const val LOADING_SHOWN_MILLIS = 1_000L
    }
}
