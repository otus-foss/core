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
import com.otusfoss.core.designsystem.shared.people.elements.avatarFill
import com.otusfoss.core.designsystem.shared.rows.components.EntrySize
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.shared.rows.components.entryNeighbors
import com.otusfoss.core.designsystem.theme.colors.FolderColor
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

/** Rows with marks before a quick use, and rows whose date leads, unread, read, and selected. */
@RunWith(RobolectricTestRunner::class)
class CompactContentRowDatesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val ticket =
        CompactRowText(
            first = line("Dein Ticket: Nachtfalter, live"),
            second = line("Halle Zwölf"),
            trailing = "Yesterday",
            marks = listOf(RowMark.Attachment),
            // Hidden: the quick use takes the folders' place.
            folders = listOf(RowFolderIcon(FolderColor.Green)),
            moreFolders = 2,
            quickUse = UiAction("12 Mar", Res.drawable.symbol_event) {},
        )
    private val code =
        CompactRowText(
            first = line("Your sign-in code"),
            second = line("Birken Bank"),
            trailing = "14:22",
            marks = listOf(RowMark.Attachment, RowMark.Flagged),
            quickUse = UiAction("482 913", Res.drawable.symbol_content_copy) {},
        )
    private val bill =
        CompactRowText(
            first = line("Rechnung für Januar"),
            second = line("Wasserwerk Birkental"),
            trailing = "Due 29 Jan",
            trailingLeads = true,
        )
    private val trial =
        bill.copy(first = line("Your trial ends soon"), second = line("Skizze"), trailing = "Trial ends 1 Feb")
    private val renewal =
        bill.copy(first = line("Your plan renews soon"), second = line("Lumen Music"), trailing = "Renews 3 Feb")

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
            Row(0, bill.copy(trailing = "29 Jan"), "WB")
            Row(1, ticket.copy(trailing = "12 Mar", trailingLeads = true), "HZ", read = true)
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun rowsNarrow() = compose.pageScreenshot("compact_row_dates_narrow") { Rows() }

    /** The sender keeps its place, then marks make room, then the quick use takes its own line. */
    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun crowdedNarrow() = compose.pageScreenshot("compact_row_crowded_narrow") { Crowded() }

    @Test
    @Config(qualifiers = "w360dp-h800dp-mdpi")
    fun crowded() = compose.pageScreenshot("compact_row_crowded") { Crowded() }

    @Test
    @Config(qualifiers = "w360dp-h1000dp-mdpi")
    fun crowdedLargeText() = compose.pageScreenshot("compact_row_crowded_large_text") { LargeText { Crowded() } }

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
            Row(0, bill, "WB")
            Row(1, long, "SK")
            Row(2, long.copy(quickUse = code.quickUse), "SK", read = true)
            Row(3, counted, "SK")
        }
    }

    @Composable
    private fun Crowded() {
        val tomorrow = UiAction("Trial ends tomorrow") {}
        val row = trial.copy(second = line("Skizze Studio"), trailing = "Yesterday", trailingLeads = false)
        val threaded = row.copy(count = "3", countPlacement = CountPlacement.AfterSecond)
        Column(
            Modifier.background(OtusColors.bgRegular).padding(InboxTokens.pageInset),
            verticalArrangement = Arrangement.spacedBy(EntryTokens.gap),
        ) {
            Row(0, row.copy(quickUse = tomorrow), "SK")
            Row(1, threaded.copy(quickUse = tomorrow, marks = listOf(RowMark.Attachment)), "SK")
            Row(2, threaded.copy(quickUse = tomorrow, marks = RowMark.entries), "SK")
            Row(3, threaded.copy(quickUse = ticket.quickUse, marks = RowMark.entries), "SK")
            Row(4, code, "BB")
        }
    }

    @Composable
    private fun Rows() {
        Column(
            Modifier.background(OtusColors.bgRegular).padding(InboxTokens.pageInset),
            verticalArrangement = Arrangement.spacedBy(EntryTokens.gap),
        ) {
            Row(0, code, "BB")
            Row(1, ticket, "HZ", read = true)
            Row(2, bill, "WB")
            Row(3, trial, "SK", read = true)
            Row(4, renewal, "LM", read = true, selected = true)
        }
    }

    @Composable
    private fun Row(
        index: Int,
        text: CompactRowText,
        initials: String,
        read: Boolean = false,
        selected: Boolean = false,
    ) {
        CompactContentRow(
            text,
            read = read,
            onClick = {},
            selection = RowSelection(selected),
            neighbors = entryNeighbors(index, ROWS),
        ) {
            Avatar(initials, fill = avatarFill(index), size = EntrySize.Compact.avatarSize)
        }
    }
}

private fun line(text: String) = RowLine(listOf(RowTextPart(text)))

private const val ROWS = 5
