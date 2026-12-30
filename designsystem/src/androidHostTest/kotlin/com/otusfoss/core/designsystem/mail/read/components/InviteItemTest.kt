package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEqualTo
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.day.components.InviteDay
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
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
                MailCard {
                    InviteItem(
                        DemoInvite.content(chosen = "Accept", fit = null),
                        day = null,
                        open = false,
                        onToggle = {},
                    )
                }
            }
        }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun open() = compose.screenshot("invite_item_open") { OpenCard(DemoInvite.content(), DemoInvite.day()) }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun overlapping() =
        compose.screenshot("invite_item_overlap") { OpenCard(DemoInvite.content(), DemoInvite.day(start = 780)) }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun acceptedLight() =
        compose.screenshot("invite_item_accepted_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            OpenCard(DemoInvite.content(chosen = "Accept", fit = null), DemoInvite.day(proposed = false))
        }

    @Test
    fun theItemOpensTheDayAndTheAnswersKeepTheirOwnTaps() {
        val taps = mutableListOf<String>()
        compose.screenshot("invite_item_taps") {
            val content = DemoInvite.content("Maybe", onAnswer = { taps += it })
            MailCard { InviteItem(content, DemoInvite.day(), open = false, onToggle = { taps += "open" }) }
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
        compose.screenshot("invite_item_pick") {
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
        compose.screenshot("invite_item_accepted") {
            val content = DemoInvite.content(chosen = "Accept", fit = null, onPick = { taps += "pick" })
            MailCard {
                InviteItem(content, DemoInvite.day(proposed = false), open = true, onToggle = { taps += "fold" })
            }
        }
        compose.onNodeWithText("Work").performClick()
        compose.onNodeWithText("Wed 14 Oct, 14:00 to 15:30").performClick()
        assertEquals(listOf("pick", "fold"), taps)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun anAnswerFoldsTheCalendarAwayWithoutAJump() {
        var answered by mutableStateOf(false)
        compose.setContent {
            val content =
                DemoInvite.content(
                    chosen = "Accept".takeIf { answered },
                    fit = "Free".takeUnless { answered },
                )
            Box(Modifier.testTag("card")) { OpenCard(content, DemoInvite.day()) }
        }
        val height = { compose.onNodeWithTag("card").getUnclippedBoundsInRoot().height }
        val before = height()
        compose.mainClock.autoAdvance = false
        answered = true
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        assertTrue(before - height() < 2.dp, "the card jumped")
        compose.mainClock.advanceTimeBy(1_000)
        assertTrue(before - height() > 20.dp, "the calendar kept its row")
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun theDayOpensOnTheInviteAndSaysEachEventsTime() {
        compose.screenshot("invite_item_early") { OpenCard(DemoInvite.content(), DemoInvite.day(start = 0)) }
        compose.onNodeWithContentDescription("Poster design review, 0:00 to 1:30, Studio 3").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun theDetailsStartOnTheHourLabelsEdgeAtAnyTextSize() {
        var fontScale by mutableStateOf(1f)
        val lines = listOf("13:00 to 13:45 in UTC", "Studio 3, West Gallery")
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                OpenCard(DemoInvite.content(lines = lines), DemoInvite.day())
            }
        }
        listOf(1f, 1.5f).forEach { scale ->
            fontScale = scale
            // The calendar's row starts with its dot.
            (lines + "Work").forEach {
                compose
                    .onNodeWithText(it)
                    .getUnclippedBoundsInRoot()
                    .left
                    .assertIsEqualTo(DayTokens.hourLabelStart, it)
            }
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun withoutADayTheDetailsStayUnderTheTitle() {
        compose.setContent {
            MailCard { InviteItem(DemoInvite.content(), day = null, open = true, onToggle = {}) }
        }
        val title = compose.onNodeWithText("Wed 14 Oct, 14:00 to 15:30", useUnmergedTree = true)
        val edge = title.getUnclippedBoundsInRoot().left
        compose
            .onNodeWithText("Studio 3")
            .getUnclippedBoundsInRoot()
            .left
            .assertIsEqualTo(edge, "place")
    }
}

@Composable
private fun OpenCard(
    content: InviteContent,
    day: InviteDay,
) = MailCard { InviteItem(content, day, open = true, onToggle = {}) }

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
        invites.forEach { MailCard { InviteItem(it, day = null, open = false, onToggle = {}) } }
    }
}

/** An invite with one step. How it fits into the day shows only once it is open. */
private fun step(
    title: String,
    action: UiAction,
    note: String? = null,
    detail: String? = null,
) = InviteContent(
    title,
    detail,
    listOf(InviteLine("Studio 3")),
    calendar = null,
    fit = "Free all day",
    InviteStep(action, note),
)
