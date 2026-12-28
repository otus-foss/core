package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.day.components.DayTimeline
import com.otusfoss.core.designsystem.shared.day.components.InviteDay
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class InviteItemTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h900dp-xhdpi")
    fun folded() = compose.screenshot("invite_item") { Lines() }

    @Test
    @Config(qualifiers = "w360dp-h900dp-xhdpi")
    fun foldedLight() =
        compose.screenshot("invite_item_light", palette = ThemeChoice(ThemeBase.Light).palette) { Lines() }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun largeText() =
        compose.screenshot("invite_item_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                MailCard { InviteItem(DemoInvite.content(chosen = "Accept", fit = null), onOpen = {}) }
            }
        }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun anOpenInviteShowsItsWholeTimeInLargeText() {
        val time = "Wed 14 Oct, 23:00 to Thu 15 Oct, 01:30"
        val content = InviteContent("Night release", time, emptyList(), calendar = null, fit = null, footer = null)
        var progress by mutableFloatStateOf(0f)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                OtusTheme { InviteCard(content, day = null, progress = { progress }, onFold = {}) }
            }
        }
        // The bounds are what the card does not cut off.
        val shown = {
            compose
                .onNodeWithText(time, useUnmergedTree = true)
                .fetchSemanticsNode()
                .boundsInRoot.height
        }
        val folded = shown()
        progress = 1f
        compose.waitForIdle()
        val layouts = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithText(time, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertFalse(layouts.single().hasVisualOverflow)
        assertTrue(shown() > folded, "Grew from $folded to ${shown()}")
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
            OpenCard(DemoInvite.content(chosen = "Accept", fit = null), DemoInvite.day(proposed = false))
        }

    @Test
    fun theItemOpensTheDayAndTheAnswersKeepTheirOwnTaps() {
        val taps = mutableListOf<String>()
        compose.screenshot("invite_item_taps") {
            val content = DemoInvite.content("Maybe", onAnswer = { taps += it })
            MailCard { InviteItem(content, onOpen = { taps += "open" }) }
        }
        compose.onNodeWithText("Wed 14 Oct, 14:00 to 15:30").performClick()
        compose.onNodeWithText("Maybe").assertIsSelected()
        compose.onNodeWithText("Decline").performClick()
        compose.waitForIdle()
        assertEquals(listOf("open", "Decline"), taps)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun theCalendarOfAnOpenInviteCanBePicked() {
        var picked = false
        compose.screenshot("invite_card_pick") {
            OpenCard(DemoInvite.content(onPick = { picked = true }), DemoInvite.day())
        }
        // Its touch target reaches past the small name.
        compose.onNodeWithText("Work", useUnmergedTree = true).performTouchInput {
            click(Offset(centerX, -10.dp.toPx()))
        }
        assertTrue(picked)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun anAnsweredInviteHasItsCalendarOnceUnderTheTime() {
        val taps = mutableListOf<String>()
        compose.screenshot("invite_card_accepted") {
            val content = DemoInvite.content(chosen = "Accept", fit = null, onPick = { taps += "pick" })
            InviteCard(content, DemoInvite.day(proposed = false), progress = { 1f }, onFold = { taps += "fold" })
        }
        compose.onNodeWithText("Work").performClick()
        compose.onNodeWithText("Wed 14 Oct, 14:00 to 15:30").performClick()
        assertEquals(listOf("pick", "fold"), taps)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun theDayOpensOnTheInviteAndSaysEachEventsTime() {
        compose.screenshot("invite_card_early") { OpenCard(DemoInvite.content(), DemoInvite.day(start = 0)) }
        compose.onNodeWithContentDescription("Poster design review, 0:00 to 1:30, Studio 3").assertIsDisplayed()
    }

    @Test
    fun aDayScrollsToTheEndOfACardThatReachesPastMidnight() {
        val ride = DemoInvite.block("Night ride", null, 1439, 1440, FolderColor.Blue)
        compose.setContent { OtusTheme { DayTimeline(InviteDay(ride, emptyList()) { "$it:00" }) } }
        compose
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.ScrollBy))
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 100_000f) }
        compose.waitForIdle()

        val card = compose.onNodeWithContentDescription("Night ride", substring = true).fetchSemanticsNode()
        assertEquals(card.size.height.toFloat(), card.boundsInRoot.height, 1f)
    }
}

@Composable
private fun OpenCard(
    content: InviteContent,
    day: InviteDay,
) = InviteCard(content, day, progress = { 1f }, onFold = {})

@Composable
private fun Lines() {
    val time = "Wed 14 Oct, 14:00 to 15:30"
    val invites =
        listOf(
            DemoInvite.content(),
            DemoInvite.content(chosen = "Accept", fit = null),
            step("Cancelled by Martin", UiAction("Remove") {}),
            step(time, UiAction("Try again") {}, note = "Your answer wasn't sent"),
            step(time, UiAction("Add") {}, detail = "Work"),
            InviteContent(
                "This event is over",
                "Wed 14 Oct, 14:00",
                listOf(InviteLine(time)),
                calendar = null,
                fit = null,
                footer = null,
            ),
        )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        invites.forEach { MailCard { InviteItem(it, onOpen = {}) } }
    }
}

private fun step(
    title: String,
    action: UiAction,
    note: String? = null,
    detail: String? = null,
) = InviteContent(title, detail, listOf(InviteLine("Studio 3")), calendar = null, fit = null, InviteStep(action, note))
