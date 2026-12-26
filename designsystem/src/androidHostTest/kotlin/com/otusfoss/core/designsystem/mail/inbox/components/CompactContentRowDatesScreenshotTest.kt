package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.pages.components.pageScreenshot
import com.otusfoss.core.designsystem.shared.people.elements.Avatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** Rows with a date to use, and rows whose date leads, unread, read, and selected. */
@RunWith(RobolectricTestRunner::class)
class CompactContentRowDatesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val ticket =
        CompactRowText(
            first = RowLine("Dein Ticket: Nachtfalter, live"),
            second = RowLine("Halle Zwölf"),
            trailing = "Yesterday",
            end = RowEnd.QuickUse(UiAction("12 Mar", Res.drawable.symbol_event) {}),
        )
    private val code =
        CompactRowText(
            first = RowLine("Your sign-in code"),
            second = RowLine("Birken Bank"),
            trailing = "14:22",
            end = RowEnd.QuickUse(UiAction("482 913", Res.drawable.symbol_content_copy) {}),
        )
    private val bill =
        CompactRowText(
            first = RowLine("Rechnung für Januar"),
            second = RowLine("Wasserwerk Birkental"),
            trailing = "Due 29 Jan",
            trailingLeads = true,
        )
    private val trial =
        bill.copy(first = RowLine("Your trial ends soon"), second = RowLine("Skizze"), trailing = "Trial ends 1 Feb")
    private val renewal =
        bill.copy(first = RowLine("Your plan renews soon"), second = RowLine("Lumen Music"), trailing = "Renews 3 Feb")

    @Test
    fun rows() = compose.pageScreenshot("compact_row_dates") { Rows() }

    @Test
    fun rowsLight() = compose.pageScreenshot("compact_row_dates_light", ThemeChoice(ThemeBase.Light).palette) { Rows() }

    @Test
    fun rowsBlack() = compose.pageScreenshot("compact_row_dates_black", ThemeChoice(ThemeBase.Black).palette) { Rows() }

    /** A date that starts with its day still reads day first. */
    @Test
    fun rowsRightToLeft() =
        compose.pageScreenshot("compact_row_dates_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { DayFirst() }
        }

    @Composable
    private fun DayFirst() {
        Column(
            Modifier.background(OtusColors.bgRegular).padding(InboxTokens.pageInset),
            verticalArrangement = Arrangement.spacedBy(EntryTokens.gap),
        ) {
            Row(bill.copy(trailing = "29 Jan"), "WB")
            Row(ticket.copy(trailing = "12 Mar", trailingLeads = true), "HZ", read = true)
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun rowsNarrow() = compose.pageScreenshot("compact_row_dates_narrow") { Rows() }

    @Test
    @Config(qualifiers = "w360dp-h1000dp-mdpi")
    fun datesLargeText() = compose.pageScreenshot("compact_row_dates_large_text") { LargeText { LongDates() } }

    @Test
    @Config(qualifiers = "w320dp-h1000dp-mdpi")
    fun datesLargeTextNarrow() =
        compose.pageScreenshot("compact_row_dates_large_text_narrow") { LargeText { LongDates() } }

    @Composable
    private fun LargeText(content: @Composable () -> Unit) {
        CompositionLocalProvider(
            LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f),
            content = content,
        )
    }

    /** A short date, a long one, and long ones over a quick use and a count. */
    @Composable
    private fun LongDates() {
        val long = trial.copy(trailing = "Trial ends 1 Feb 2028")
        val counted = long.copy(count = "3", countPlacement = CountPlacement.BeforeTrailing)
        Column(
            Modifier.background(OtusColors.bgRegular).padding(InboxTokens.pageInset),
            verticalArrangement = Arrangement.spacedBy(EntryTokens.gap),
        ) {
            Row(bill, "WB")
            Row(long, "SK")
            Row(long.copy(end = code.end), "SK", read = true)
            Row(counted, "SK")
        }
    }

    @Composable
    private fun Rows() {
        Column(
            Modifier.background(OtusColors.bgRegular).padding(InboxTokens.pageInset),
            verticalArrangement = Arrangement.spacedBy(EntryTokens.gap),
        ) {
            Row(code, "BB")
            Row(ticket, "HZ", read = true)
            Row(bill, "WB")
            Row(trial, "SK", read = true)
            Row(renewal, "LM", read = true, selected = true)
        }
    }

    @Composable
    private fun Row(
        text: CompactRowText,
        initials: String,
        read: Boolean = false,
        selected: Boolean = false,
    ) {
        CompactContentRow(
            text,
            read = read,
            taps = EntryTaps({}),
            selection = RowSelection(selected),
        ) {
            Avatar(initials, size = EntryTokens.avatarSize)
        }
    }
}
