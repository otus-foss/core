package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.day.components.InviteDay
import com.otusfoss.core.designsystem.shared.rows.components.StripCard
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class InviteStripTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h900dp-xhdpi")
    fun folded() = compose.screenshot("invite_strip") { Strips() }

    @Test
    @Config(qualifiers = "w360dp-h900dp-xhdpi")
    fun foldedLight() =
        compose.screenshot("invite_strip_light", palette = ThemeChoice(ThemeBase.Light).palette) { Strips() }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun largeText() =
        compose.screenshot("invite_strip_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                InviteStrip(DemoInvite.content(chosen = "Accept"), onOpen = {})
            }
        }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun open() = compose.screenshot("invite_card") { OpenCard(DemoInvite.content(), DemoInvite.day()) }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun overlapping() =
        compose.screenshot("invite_card_overlap") { OpenCard(DemoInvite.content(), DemoInvite.day(start = 780)) }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun acceptedLight() =
        compose.screenshot("invite_card_accepted_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            OpenCard(DemoInvite.content(chosen = "Accept"), DemoInvite.day(proposed = false))
        }

    @Test
    fun theTextOpensTheDayAndTheCalendarAndAnswersKeepTheirOwnTaps() {
        val taps = mutableListOf<String>()
        compose.screenshot("invite_strip_taps") {
            val content = DemoInvite.content("Maybe", onPick = { taps += "pick" }, onAnswer = { taps += it })
            InviteStrip(content, onOpen = { taps += "open" })
        }
        compose.onNodeWithText("Studio 3", useUnmergedTree = true).performTouchInput { click() }
        // Its touch target reaches past the small name.
        compose.onNodeWithText("Work", useUnmergedTree = true).performTouchInput {
            click(Offset(centerX, -10.dp.toPx()))
        }
        compose.onNodeWithText("Maybe").assertIsSelected()
        compose.onNodeWithText("Decline").performClick()
        compose.waitForIdle()
        assertEquals(listOf("open", "pick", "Decline"), taps)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun theDayOpensOnTheInviteAndSaysEachEventsTime() {
        compose.screenshot("invite_card_early") { OpenCard(DemoInvite.content(), DemoInvite.day(start = 0)) }
        compose.onNodeWithContentDescription("Poster design review, 0:00 to 1:30, Studio 3").assertIsDisplayed()
    }
}

@Composable
private fun OpenCard(
    content: InviteContent,
    day: InviteDay,
) = StripCard { InviteCard(content, day, onFold = {}) }

@Composable
private fun Strips() {
    val time = "Wed 14 Oct, 14:00 to 15:30"
    val work = InviteCalendarLabel("Work", FolderColor.Blue, onPick = null)
    val studio = listOf(InviteLine("Studio 3"))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        InviteStrip(DemoInvite.content(), onOpen = {})
        InviteStrip(DemoInvite.content(chosen = "Accept", fit = null), onOpen = {})
        InviteStrip(DemoInvite.content(lines = emptyList(), fit = null), onOpen = {})
        InviteStrip(
            InviteContent(
                "Cancelled by Martin",
                listOf(InviteLine(time, struck = true)),
                InviteCalendarLabel("Exhibitions and openings", FolderColor.Default, onPick = null),
                fit = null,
                InviteStep(UiAction("Remove from calendar") {}),
            ),
            onOpen = null,
        )
        InviteStrip(
            InviteContent(time, studio, work, null, InviteStep(UiAction("Try again") {}, "Your answer wasn't sent")),
            onOpen = {},
        )
        InviteStrip(
            InviteContent(time, studio + InviteLine("This event is over"), null, fit = null, footer = null),
            onOpen = null,
        )
    }
}
