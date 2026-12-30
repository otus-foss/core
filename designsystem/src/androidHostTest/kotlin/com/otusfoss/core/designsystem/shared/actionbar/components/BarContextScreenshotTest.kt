package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_send
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** An [ActionBar] with a [BarContext]: the action over what it applies to, as one button. */
@RunWith(RobolectricTestRunner::class)
class BarContextScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun shellRunsPrimary() {
        var sent = 0
        compose.setContent {
            ActionBar(
                BarAction(UiAction("Send", Res.drawable.symbol_send) { sent++ }),
                context = BarContext("Ada Lovelace", BarToken.Person(DemoPeople.ada)),
            )
        }
        compose.onNodeWithContentDescription("Send, Ada Lovelace").performClick()
        assertEquals(1, sent)
    }

    @Test
    fun theActionStandsOverWhatItAppliesTo() = compose.screenshot("bar_context") { Contexts() }

    @Test
    fun theActionStandsOverWhatItAppliesToInLight() =
        compose.screenshot("bar_context_light", palette = ThemeChoice(ThemeBase.Light).palette) { Contexts() }

    @Test
    fun aLabelTooLongForItsLineGivesWayToTheShorterWords() {
        var width by mutableStateOf(400.dp)
        compose.setContent {
            Box(Modifier.width(width)) {
                ActionBar(
                    BarAction(UiAction("Move to 10:15 and send", Res.drawable.symbol_send) {}),
                    context =
                        BarContext(
                            "3 people",
                            BarToken.People(DemoPeople.ada, 3, DemoPeople.grace),
                            whenTight = BarWords("Send invites", "Move to 10:15"),
                        ),
                )
            }
        }
        val shows = { text: String -> compose.onNodeWithText(text, useUnmergedTree = true).assertExists() }
        shows("3 people")

        width = 280.dp

        shows("Send invites")
        shows("Move to 10:15")
        compose.onNodeWithContentDescription("Move to 10:15 and send, 3 people").assertExists()
    }

    @Composable
    private fun Contexts() =
        OnPage {
            val send = { enabled: Boolean ->
                BarAction(UiAction("Send", Res.drawable.symbol_send, enabled = enabled) {})
            }
            ActionBar(send(true), context = BarContext("Ada", BarToken.Person(DemoPeople.ada)))
            val two = BarToken.People(DemoPeople.ada, 4, DemoPeople.grace)
            ActionBar(send(true), context = BarContext("4 people", two))
            ActionBar(send(true), context = BarContext("8:00, 4 people", BarToken.Date("Oct", "14")))
            ActionBar(send(false), context = BarContext("4 people", two))
            ActionBar(send(true))
            ActionBar(send(false))
        }

    @Test
    fun theDateInItsSquareKeepsItsSizeWithLargeText() {
        var textScale by mutableFloatStateOf(1f)
        compose.setContent {
            OnPage(textScale = textScale) {
                ActionBar(
                    BarAction(UiAction("Save", Res.drawable.symbol_send) {}),
                    context = BarContext("17:00 to 17:30", BarToken.Date("Oct", "14")),
                )
            }
        }
        val daySize = { compose.onNodeWithText("14", useUnmergedTree = true).fetchSemanticsNode().size }
        val normal = daySize()

        textScale = 2f

        assertEquals(normal, daySize())
    }
}
