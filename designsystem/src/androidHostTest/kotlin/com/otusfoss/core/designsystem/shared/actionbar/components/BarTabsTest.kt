package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_view_agenda
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Labelled tabs in the action bar: how they share the width, and how they read. */
@RunWith(RobolectricTestRunner::class)
class BarTabsTest {
    @get:Rule
    val compose = createComposeRule()

    private val opened = mutableListOf<String>()

    private fun views(selected: Int) =
        BarTabs(
            listOf("Agenda", "Day", "Month").map { UiAction(it, Res.drawable.symbol_view_agenda) { opened += it } },
            selected,
        )

    @Test
    fun aWideBarKeepsThePrimaryLabelAndTheTabsOwnWidth() {
        val fit = fitTabs(count = 4, width = 388.dp, widestLabel = 41.dp, primaryLabel = 75.dp)
        assertFalse(fit.iconOnly)
        assertEquals(54.dp, fit.tabWidth)
        assertEquals(234.dp, fit.groupWidth)
    }

    @Test
    fun tabsNarrowBeforeThePrimaryGivesUpItsLabel() {
        val fit = fitTabs(count = 4, width = 380.dp, widestLabel = 41.dp, primaryLabel = 75.dp)
        assertFalse(fit.iconOnly)
        assertEquals(52.75.dp, fit.tabWidth)
    }

    @Test
    fun aNarrowBarShowsThePrimaryAsItsIcon() {
        val fit = fitTabs(count = 4, width = 344.dp, widestLabel = 44.dp, primaryLabel = 86.dp)
        assertTrue(fit.iconOnly)
        assertEquals(274.dp, fit.groupWidth)
        assertEquals(64.dp, fit.tabWidth)
        assertEquals(1f, fit.labelScale)
    }

    @Test
    fun aBarTooNarrowBesideTheIconGivesTheTabsARowOfTheirOwn() {
        val fit = fitTabs(count = 4, width = 248.dp, widestLabel = 41.dp, primaryLabel = 75.dp)
        assertEquals(248.dp, fit.groupWidth)
        assertEquals(57.5.dp, fit.tabWidth)
        assertFalse(fit.iconOnly)
    }

    @Test
    fun labelsKeepAsMuchOfALargeTextSizeAsFits() {
        val fit = fitTabs(count = 4, width = 344.dp, widestLabel = 88.dp, primaryLabel = 170.dp)
        assertEquals(60f / 88f, fit.labelScale)
    }

    @Test
    fun theCurrentViewIsTheSelectedTabAndAnotherOpensWithATap() {
        compose.setContent { OtusTheme { ActionBar(newEvent(), tabs = views(selected = 1)) } }
        compose.onNodeWithText("Day").assertIsSelected()
        compose.onNodeWithText("Month").assertIsNotSelected().performClick()
        assertEquals(listOf("Month"), opened)
    }

    @Test
    fun screenReadersHearThePrimaryByItsLabel() {
        compose.setContent { OtusTheme { ActionBar(newEvent(), tabs = views(selected = 0)) } }
        compose.onNodeWithContentDescription("New event").assertIsDisplayed()
    }

    @Test
    fun theSelectedTabHasToBeOneOfTheTabs() {
        assertFailsWith<IllegalArgumentException> { views(selected = 3) }
    }

    private fun newEvent() = BarAction(UiAction("New event", Res.drawable.symbol_add) {})
}
