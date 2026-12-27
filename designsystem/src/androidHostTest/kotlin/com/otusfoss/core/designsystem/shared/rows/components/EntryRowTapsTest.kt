package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.swipe.components.SwipeAction
import com.otusfoss.core.designsystem.shared.swipe.components.SwipeActions
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** What a touch does on an [EntryRow]'s avatar, and on the rest of it. */
@RunWith(RobolectricTestRunner::class)
class EntryRowTapsTest {
    @get:Rule
    val compose = createComposeRule()

    private val done = mutableListOf<String>()
    private var selection by mutableStateOf<RowSelection?>(null)
    private val row get() = compose.onNodeWithTag(ROW)

    @Test
    fun theAvatarSelectsAndTheRestOfTheRowOpens() {
        show()
        row.performTouchInput { click(avatarEdge()) }
        row.performTouchInput { longClick(avatarEdge()) }
        assertEquals(listOf(SELECT, SELECT), done)
        done.clear()
        row.performTouchInput { click(textEdge()) }
        row.performTouchInput { longClick(textEdge()) }
        assertEquals(listOf(OPEN, HOLD), done)
    }

    @Test
    fun theAvatarSideReachesOverTheRowsWholeHeight() {
        show()
        row.performTouchInput { click(avatarEdge().copy(y = 1f)) }
        row.performTouchInput { click(avatarEdge().copy(y = height - 1f)) }
        assertEquals(listOf(SELECT, SELECT), done)
    }

    @Test
    fun theAvatarSideFollowsARightToLeftRow() {
        show(direction = LayoutDirection.Rtl)
        row.performTouchInput { click(Offset(width - avatarEdge().x, centerY)) }
        row.performTouchInput { click(avatarEdge()) }
        assertEquals(listOf(SELECT, OPEN), done)
    }

    @Test
    fun withoutSelectingTheAvatarDoesWhatTheRowDoes() {
        show(selects = false)
        row.performTouchInput { click(avatarEdge()) }
        row.performTouchInput { longClick(avatarEdge()) }
        assertEquals(listOf(OPEN, HOLD), done)
    }

    @Test
    fun screenReadersFindOneButtonThatOffersSelectUntilTheListIsSelecting() {
        show()
        compose.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(1)
        val select = row.fetchSemanticsNode().config[SemanticsActions.CustomActions].single()
        assertEquals("Select", select.label)
        select.action()
        assertEquals(listOf(SELECT), done)
        selection = RowSelection(selected = true)
        compose.waitForIdle()
        assertFalse(SemanticsActions.CustomActions in row.fetchSemanticsNode().config)
    }

    /** The last point of the avatar's side, in a row of [LayoutDirection.Ltr]. */
    private fun TouchInjectionScope.avatarEdge() = Offset(EntryTokens.avatarSideWidth.toPx() - 1f, centerY)

    private fun TouchInjectionScope.textEdge() = Offset(EntryTokens.avatarSideWidth.toPx() + 1f, centerY)

    private fun show(
        direction: LayoutDirection = LayoutDirection.Ltr,
        selects: Boolean = true,
    ) = compose.setContent {
        OtusTheme {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                EntryRow(
                    EntryTaps({ done += OPEN }, { done += HOLD }, onSelect = { done += SELECT }.takeIf { selects }),
                    leading = { PersonAvatar(DemoPeople.mira.avatar, EntryTokens.avatarSize) },
                    Modifier.width(300.dp).testTag(ROW),
                    selection = selection,
                ) { Text(DemoPeople.mira.name) }
            }
        }
    }

    @Test
    fun screenReadersFindTheRowsSwipesBesideSelect() {
        compose.setContent {
            OtusTheme {
                SwipeActions(
                    startToEnd = SwipeAction(UiAction("Archive", Res.drawable.symbol_archive) {}),
                    endToStart = SwipeAction(UiAction("Delete", Res.drawable.symbol_delete) {}),
                ) {
                    EntryRow(
                        EntryTaps({}, onSelect = {}),
                        leading = {},
                        Modifier.width(300.dp).testTag(ROW),
                    ) { Text("Lunch") }
                }
            }
        }
        val offered = row.fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Select", "Archive", "Delete"), offered.map { it.label })
    }

    @Test
    fun screenReadersFindTheSwipesOfARowWithoutSelect() {
        compose.setContent {
            OtusTheme {
                SwipeActions(
                    startToEnd = SwipeAction(UiAction("Accept", Res.drawable.symbol_archive) {}),
                    endToStart = SwipeAction(UiAction("Decline", Res.drawable.symbol_delete) {}),
                ) {
                    EntryRow(EntryTaps({}), leading = {}, Modifier.width(300.dp).testTag(ROW)) { Text("Lunch") }
                }
            }
        }
        val offered = row.fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Accept", "Decline"), offered.map { it.label })
    }

    private companion object {
        const val ROW = "row"
        const val OPEN = "open"
        const val HOLD = "hold"
        const val SELECT = "select"
    }
}
