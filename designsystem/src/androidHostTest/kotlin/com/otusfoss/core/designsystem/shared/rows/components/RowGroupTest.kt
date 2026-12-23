package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A [GroupRow]'s value must leave the label and the chevron their place. */
@RunWith(RobolectricTestRunner::class)
class RowGroupTest {
    @get:Rule
    val compose = createComposeRule()

    private val longValue = "Birkental community theatre rehearsals and concerts"
    private val longLabel = "Date and time of the appointment at the practice"
    private val date = "Fri 12 Mar, 20:00"

    @Test
    fun aRowWithNothingToDoIsNoButtonAndStillReadsAsOne() {
        compose.setContent { OtusTheme { GroupRow(Res.drawable.symbol_event, "Calendar", null, value = "Personal") } }
        val row = compose.onNodeWithText("Calendar").fetchSemanticsNode().config
        assertFalse(SemanticsActions.OnClick in row)
        assertEquals(listOf("Calendar", "Personal"), row[SemanticsProperties.Text].map { it.text })
    }

    @Test
    fun aShortValueStandsAtTheEndOfTheLabelsLine() {
        show("Date", date)
        assertTrue(bounds("Date").right < bounds(date).left)
        assertEquals(bounds("Date").center.y, bounds(date).center.y, absoluteTolerance = 1f)
        assertEquals(chevronStart() - gap(), bounds(date).right, absoluteTolerance = 1f)
    }

    @Test
    fun aLongValueGoesUnderTheLabelAndLeavesTheChevronInTheRow() {
        show("Calendar", longValue)
        assertTrue(bounds("Calendar").bottom <= bounds(longValue).top)
        assertEquals(chevronStart() - gap(), bounds(longValue).right, absoluteTolerance = 1f)
    }

    @Test
    fun aDateStaysWholeUnderALongLabel() {
        show(longLabel, date)
        assertFalse(layout(date).hasVisualOverflow)
        assertTrue(bounds(longLabel).bottom <= bounds(date).top)
    }

    @Test
    fun largeTextCutsNeitherTheWordsNorTheTime() {
        show("Date and time", date, tint = null, fontScale = 2f)
        assertEquals(1, layout("Date and time").lineCount)
        assertFalse(layout(date).hasVisualOverflow)
    }

    @Test
    fun aDateThatIsWiderThanTheRowTakesASecondLine() {
        show("Date and time", date, tint = null, fontScale = 2f, width = 288)
        assertEquals(2, layout(date).lineCount)
        assertFalse(layout(date).hasVisualOverflow)
    }

    private fun show(
        label: String,
        value: String,
        tint: Color? = FolderColor.Blue.tint,
        fontScale: Float = 1f,
        width: Int = WIDTH,
    ) = compose.setContent {
        OtusTheme {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                // The theme's surface stretches its child, so the row sits in a box that does not.
                Box {
                    GroupRow(
                        Res.drawable.symbol_event,
                        label,
                        onClick = {},
                        Modifier.width(width.dp),
                        value = value,
                        opens = true,
                        valueTint = tint,
                    )
                }
            }
        }
    }

    private fun bounds(text: String) =
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun layout(text: String): TextLayoutResult =
        buildList<TextLayoutResult> {
            compose
                .onNodeWithText(text, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(this) }
        }.single()

    private fun gap() = with(compose.density) { SettingTokens.rowGap.toPx() }

    private fun chevronStart() = with(compose.density) { (WIDTH.dp - SheetTokens.inset - Sizes.iconSize).toPx() }

    private companion object {
        const val WIDTH = 320
    }
}
