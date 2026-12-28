package com.otusfoss.core.designsystem.mail.sidebar.components

import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.sidebar.elements.PinnedTile
import com.otusfoss.core.designsystem.mail.sidebar.elements.SidebarMailboxTile
import com.otusfoss.core.designsystem.mail.sidebar.elements.SidebarTileSize
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_bookmark
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.resources.symbol_draft
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.resources.symbol_report
import com.otusfoss.core.designsystem.resources.symbol_send
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.jetbrains.compose.resources.DrawableResource
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class SidebarMailboxGridScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun tilesOfEverySize() =
        compose.screenshot("sidebar_mailbox_grid") {
            SidebarMailboxGrid(TILES, Modifier.width(320.dp), sizeOf = { it.size }) { tile ->
                SidebarMailboxTile(
                    tile.label,
                    tile.icon,
                    selected = tile.label == "Inbox",
                    {},
                    count = tile.count,
                    size = tile.size,
                )
            }
        }

    @Test
    fun longLabelsFadeOut() =
        compose.screenshot("sidebar_mailbox_grid_long_labels") {
            SidebarMailboxGrid(LONG_TILES, Modifier.width(320.dp), sizeOf = { it.size }) { tile ->
                SidebarMailboxTile(
                    tile.label,
                    tile.icon,
                    selected = tile.count == null,
                    {},
                    count = tile.count,
                    size = tile.size,
                )
            }
        }

    @Test
    fun aRightToLeftRowStartsAtTheRight() {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SidebarMailboxGrid(listOf("Inbox", "Sent"), Modifier.width(320.dp)) { Text(it) }
            }
        }

        val first = compose.onNodeWithText("Inbox").getBoundsInRoot()
        val second = compose.onNodeWithText("Sent").getBoundsInRoot()

        assertTrue(first.left > second.left, "Inbox at $first, Sent at $second")
    }

    @Test
    fun editorShowsHandlesOnEveryTile() =
        compose.screenshot("sidebar_tile_editor") {
            SidebarTileEditor(
                TILES,
                tileOf = { EditableTile(it.label, it.label, it.size) },
                onMove = { _, _ -> },
                onResize = { _, _ -> },
                onRemove = {},
                modifier = Modifier.width(344.dp),
            ) { tile -> PinnedTile(tile.label, tile.icon) }
        }

    private data class Tile(
        val label: String,
        val icon: DrawableResource,
        val count: String? = null,
        val size: SidebarTileSize = SidebarTileSize.Small,
    )

    private companion object {
        // Junk is too wide for the rest of its row, so it starts the next and leaves a gap.
        val TILES =
            listOf(
                Tile("Inbox", Res.drawable.symbol_inbox, "42", SidebarTileSize.Full),
                Tile("Read later", Res.drawable.symbol_bookmark, "2"),
                Tile("Drafts", Res.drawable.symbol_draft, "1", SidebarTileSize.Wide),
                Tile("Sent", Res.drawable.symbol_send),
                Tile("Archive", Res.drawable.symbol_archive, "5"),
                Tile("Junk", Res.drawable.symbol_report, "4", SidebarTileSize.Wide),
                Tile("Trash", Res.drawable.symbol_delete),
            )

        // Archive fits, so it stays sharp beside the labels that fade.
        val LONG_TILES =
            listOf(
                Tile("Unread receipts", Res.drawable.symbol_bookmark),
                Tile("Newsletters to read", Res.drawable.symbol_inbox, "12"),
                Tile("Archive", Res.drawable.symbol_archive, "5"),
                Tile("Receipts from the Analytical Society", Res.drawable.symbol_draft, "3", SidebarTileSize.Wide),
            )
    }
}
