package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.resources.symbol_local_shipping
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.resources.symbol_reply
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.pages.components.PageText
import com.otusfoss.core.designsystem.shared.pages.components.pageScreenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.elements.Avatar
import com.otusfoss.core.designsystem.shared.people.elements.AvatarBadge
import com.otusfoss.core.designsystem.shared.people.elements.BadgedAvatar
import com.otusfoss.core.designsystem.shared.rows.components.EntrySize
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import com.otusfoss.core.designsystem.shared.rows.components.rowSelection
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import com.otusfoss.core.designsystem.theme.typography.AppFont
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class CompactContentRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val plan =
        CompactRowText(
            first = RowLine("Q4 launch plan"),
            second = RowLine("Grace Hopper"),
            trailing = "10:42",
            end = RowEnd.Mark(RowMark.Attachment),
            preview = "The new dates are in the shared folder, please check the second page before Thursday.",
        )

    /** One row for each thing that can end it, unread ones first. */
    private val kinds =
        listOf(
            plan.copy(
                first = RowLine("Your sign-in code"),
                end = RowEnd.QuickUse(UiAction("482 913", Res.drawable.symbol_content_copy) {}),
            ),
            plan.copy(first = RowLine("Print fair planning"), end = RowEnd.Mark(RowMark.Invite)),
            plan.copy(first = RowLine("Contract for the gallery"), end = RowEnd.Mark(RowMark.Flagged)),
            plan.copy(
                first = RowLine("Your parcel is on its way"),
                count = "2",
                end = RowEnd.QuickUse(UiAction("Track", Res.drawable.symbol_local_shipping) {}),
            ),
            plan.copy(first = RowLine("A long read on bridges"), end = RowEnd.Mark(RowMark.ReadLater)),
            plan.copy(first = RowLine("Launch checklist")),
            plan.copy(first = RowLine("Receipt for October"), end = RowEnd.Folder(FolderColor.Green)),
            plan.copy(
                first = RowLine("Welcome aboard"),
                end = RowEnd.Folder(color = null, icon = Res.drawable.symbol_inbox),
            ),
            plan.copy(
                first = RowLine("German terms review"),
                second = RowLine("Reminder · Ada Lovelace", icon = Res.drawable.symbol_notifications),
                end = null,
            ),
        )

    @Test
    fun kinds() = compose.pageScreenshot("compact_row_kinds") { Kinds() }

    @Test
    fun kindsLight() = compose.pageScreenshot("compact_row_kinds_light", LIGHT) { Kinds() }

    @Test
    fun kindsBlack() = compose.pageScreenshot("compact_row_kinds_black", BLACK) { Kinds() }

    /** A line's icon stands on the middle of the capitals, on either line of a row. */
    @Test
    @Config(qualifiers = ZOOMED)
    fun lineIcons() = compose.pageScreenshot("compact_row_line_icons") { LineIcons() }

    @Test
    @Config(qualifiers = ZOOMED)
    fun lineIconsLight() = compose.pageScreenshot("compact_row_line_icons_light", LIGHT) { LineIcons() }

    /** Figtree's metrics differ most from the system font's. */
    @Test
    @Config(qualifiers = ZOOMED)
    fun lineIconsFigtree() =
        compose.pageScreenshot("compact_row_line_icons_figtree") {
            OtusTheme(font = AppFont.Figtree) { PageText { LineIcons() } }
        }

    @Test
    fun selecting() = compose.pageScreenshot("compact_row_selecting") { Selecting() }

    @Test
    fun selectingLight() = compose.pageScreenshot("compact_row_selecting_light", LIGHT) { Selecting() }

    @Test
    fun selectingBlack() = compose.pageScreenshot("compact_row_selecting_black", BLACK) { Selecting() }

    @Test
    fun sizes() =
        compose.pageScreenshot("compact_row_sizes") {
            Page {
                EntrySize.entries.forEach { Row(plan, size = it) }
            }
        }

    @Test
    fun withBadge() = compose.pageScreenshot("compact_row_badge") { Page { Row(plan, badge = true) } }

    /** A name and a subject too long for the row, with the count at each of its places. */
    @Test
    fun longLines() =
        compose.pageScreenshot("compact_row_long_lines") {
            Page {
                CountPlacement.entries.forEach {
                    Row(
                        plan.copy(
                            first = RowLine("Ada Lovelace, Linus Torvalds, and Edsger Dijkstra"),
                            second = RowLine("Notes on the analytical engine and a very long subject"),
                            count = "12",
                            countPlacement = it,
                        ),
                    )
                }
            }
        }

    @Test
    fun previewLines() =
        compose.pageScreenshot("compact_row_preview") {
            Page {
                Row(plan.copy(previewLines = 1))
                Row(plan.copy(previewLines = 2), read = true)
            }
        }

    @Composable
    private fun Kinds() =
        Page {
            kinds.forEachIndexed { index, text -> Row(text, read = index >= UNREAD_KINDS, size = EntrySize.Compact) }
        }

    @Composable
    private fun LineIcons() =
        Page {
            val replied = RowLine("Martin Keller replied", icon = Res.drawable.symbol_reply)
            val subject = RowLine("Afterlight print approval")
            Row(plan.copy(first = subject, second = replied, end = null))
            Row(plan.copy(first = replied, second = subject))
            Row(kinds.last(), read = true)
        }

    /** One selected row alone, then two that touch, one of them read, with a count and a shortcut. */
    @Composable
    private fun Selecting() =
        Page {
            val rows = listOf(plan, plan, kinds.first(), kinds[UNREAD_KINDS], plan)
            val selected = setOf(0, 2, 3)
            rows.forEachIndexed { index, text ->
                Row(text, read = index >= UNREAD_KINDS, rowSelection(rows.indices.toList(), index, selected))
            }
        }

    @Composable
    private fun Page(rows: @Composable () -> Unit) =
        Column(
            Modifier.background(OtusColors.bgRegular).padding(InboxTokens.pageInset),
            verticalArrangement = Arrangement.spacedBy(EntryTokens.gap),
        ) { rows() }

    @Composable
    private fun Row(
        text: CompactRowText,
        read: Boolean = false,
        selection: RowSelection? = null,
        size: EntrySize = EntrySize.Comfortable,
        badge: Boolean = false,
    ) = CompactContentRow(text, read, EntryTaps({}), selection = selection, size = size) {
        BadgedAvatar(if (badge) ({ AvatarBadge("S") }) else null) {
            Avatar(DemoPeople.grace.initials, size = EntryTokens.avatarSize)
        }
    }

    private companion object {
        val LIGHT = ThemeChoice(ThemeBase.Light).palette
        val BLACK = ThemeChoice(ThemeBase.Black).palette

        const val ZOOMED = "w360dp-h640dp-xxxhdpi"

        /** How many of [kinds], from the start, are unread. */
        const val UNREAD_KINDS = 3
    }
}
