package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.calendar.month.OCTOBER
import com.otusfoss.core.designsystem.calendar.month.TODAY
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_search
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.shared.panels.components.ChipPlacement
import com.otusfoss.core.designsystem.shared.panels.components.ContextPanel
import com.otusfoss.core.designsystem.shared.panels.elements.PanelNavigation
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** The month on the page under its arrow pill, and the sheet that picks a date. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class MonthCardScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun upcoming() = compose.screenScreenshot("month_card_upcoming") { MonthView(TODAY, showsSelection = false) }

    @Test
    fun anotherDaySelected() =
        compose.screenScreenshot("month_card_day_selected") { MonthView(LocalDate(2026, 10, 24), onToday = {}) }

    @Test
    fun largeText() =
        compose.screenScreenshot("month_card_large_text") {
            val density = Density(LocalDensity.current.density, fontScale = 2f)
            CompositionLocalProvider(LocalDensity provides density) { MonthView(TODAY, onToday = {}) }
        }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun narrowPhone() = compose.screenScreenshot("month_card_narrow_phone") { MonthView(TODAY, onToday = {}) }

    @Test
    fun dateSheet() =
        compose.screenScreenshot("date_sheet") {
            WithBackDispatcher { DateSheet(sampleDates(), onDismiss = {}, onConfirm = {}) }
        }

    /** The days before the first allowed one are muted, and no arrow leads to the month before. */
    @Test
    fun dateSheetWithLimits() =
        compose.screenScreenshot("date_sheet_limits") {
            val dates = sampleDates(events = emptyList()).copy(allowed = TODAY..LocalDate(2027, 10, 12))
            WithBackDispatcher { DateSheet(dates, onDismiss = {}, onConfirm = {}, "Choose date") }
        }

    @Composable
    private fun MonthView(
        selected: LocalDate,
        showsSelection: Boolean = true,
        onToday: (() -> Unit)? = null,
    ) {
        Column(
            Modifier.fillMaxSize().background(OtusColors.bgRegular),
            verticalArrangement = Arrangement.spacedBy(PanelTokens.panelInset),
        ) {
            ContextPanel(
                navigation = { PanelNavigation("Open navigation", {}) },
                placement = ChipPlacement.None,
                trailingAction = {
                    IconButton("Search", {}, look = IconButtonLook.Bare) { Symbol(Res.drawable.symbol_search) }
                },
            ) {
                MonthPill(OCTOBER, onPrevious = {}, onNext = {}, onToday = onToday)
            }
            val dates = sampleDates(selected..selected).copy(showsSelection = showsSelection)
            MonthCard(OCTOBER, dates, onSelect = {}, onShow = {})
        }
    }
}
