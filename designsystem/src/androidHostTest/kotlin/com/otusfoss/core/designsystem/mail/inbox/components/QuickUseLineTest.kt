package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Who gets the room on a row's second line. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class QuickUseLineTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theSenderKeepsRoomBesideEveryMark() {
        show(226.dp, marks = RowMark.entries)
        assertTrue(sender().width >= least(), "${sender().width} of ${least()}")
        assertEquals(sender().center.y, use().center.y, absoluteTolerance = 1f)
    }

    @Test
    fun aShortSenderStaysWhole() {
        show(226.dp, sender = "Ada", marks = RowMark.entries)
        val crowded = sender("Ada").width
        assertTrue(crowded > 0 && crowded < least())
    }

    @Test
    fun largeTextGivesALongQuickUseItsOwnLine() {
        show(266.dp, fontScale = 2f)
        assertTrue(use().top >= sender().bottom)
        assertTrue(sender().width >= least() * 2)
    }

    @Test
    fun theQuickUseStaysAsTallAsTheTextLine() {
        show(600.dp, fontScale = 2f)
        assertTrue(use().height <= sender().height)
    }

    private fun show(
        width: Dp,
        sender: String = SENDER,
        marks: List<RowMark> = emptyList(),
        fontScale: Float = 1f,
    ) = compose.setContent {
        val row =
            CompactRowText(
                first = RowLine(emptyList()),
                second = RowLine(listOf(RowTextPart(sender))),
                trailing = "",
                marks = marks,
            )
        val style = LineStyle(OtusColors.text2, InboxTokens.compactLineSize, InboxTokens.compactLineHeight)
        OtusTheme {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                Box {
                    Box(Modifier.width(width)) {
                        QuickUseLine(row, UiAction(USE, onClick = {}), count = "3", style, OtusColors.text2)
                    }
                }
            }
        }
    }

    private fun least() = with(compose.density) { InboxTokens.leastLineWidth.toPx() } - 1

    private fun sender(text: String = SENDER): Rect = bounds(text)

    /** The pill keeps its label's text inside for its crossfade, so the outer node counts. */
    private fun use(): Rect = bounds(USE)

    private fun bounds(text: String): Rect =
        compose
            .onAllNodesWithText(text, useUnmergedTree = true)
            .onFirst()
            .fetchSemanticsNode()
            .boundsInRoot

    private companion object {
        const val SENDER = "Skizze Studio"
        const val USE = "Trial ends tomorrow"
    }
}
