package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h892dp-xxhdpi")
class ShipmentUpdatesTest {
    @get:Rule val compose = createComposeRule()

    private val copy = UiAction("Copy tracking number", Res.drawable.symbol_content_copy) {}
    private val track = UiAction("Open tracking") {}
    private val shownPages = mutableListOf<Int>()

    private fun updates(
        count: Int,
        shown: Int = -1,
    ) = List(count) { index ->
        val label =
            if (index == count - 1) {
                "Your order from Galaxus has a new delivery update"
            } else {
                "Update ${index + 1}"
            }
        ShipmentUpdate(label, "${15 - index} Oct", shown = index == shown) { shownPages += index }
    }

    @Composable
    private fun Card(updates: List<ShipmentUpdate>) {
        MailCard {
            ShipmentItem(
                "Out for delivery",
                "99.35.123456.12345678",
                copy,
                track,
                open = true,
                onToggle = {},
                estimate = "Sun 18 Oct, 10:00 to 12:00",
                updates = updates,
            )
        }
    }

    @Test
    fun eachUpdateIsTallEnoughToTap() {
        compose.setContent { OtusTheme { Card(updates(3)) } }
        listOf("Update 1", "Update 2").forEach { compose.onNodeWithText(it).assertHeightIsAtLeast(48.dp) }
    }

    @Test
    fun aFourthUpdateGetsItsOwnRow() {
        compose.screenshot(
            "shipment_updates",
            palette = ThemeChoice(ThemeBase.Light).palette,
        ) { Card(updates(4, shown = 1)) }
        compose.onNodeWithText("Update 1").assertIsDisplayed()
        compose.onNodeWithText("Your order from Galaxus has a new delivery update").assertIsDisplayed()
        compose.onNodeWithText("earlier", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Update 2").performClick()
        assertEquals(listOf(1), shownPages)
    }

    @Test
    fun olderUpdatesFoldIntoOneRowThatTurnsToTheNewestOfThem() {
        compose.screenshot("shipment_updates_folded") { Card(updates(5, shown = 4)) }
        compose.onNodeWithText("Update 3").assertIsDisplayed()
        compose.onNodeWithText("Update 4").assertDoesNotExist()
        compose.onNodeWithText("+2 earlier").performClick()
        assertEquals(listOf(3), shownPages)
    }
}
