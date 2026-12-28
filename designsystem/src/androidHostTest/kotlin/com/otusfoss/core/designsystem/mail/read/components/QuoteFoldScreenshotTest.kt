package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class QuoteFoldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** A long quote, its first lines fading out above "Show quoted text". */
    @Test
    fun folded() =
        compose.screenshot("quote_fold_folded") {
            QuoteFold(LATEST, expanded = false, {}, Modifier.width(344.dp), deeper = DEEPER)
        }

    /** Unfolded, with the levels it quotes nested under their own pills. */
    @Test
    fun expanded() =
        compose.screenshot("quote_fold_expanded") {
            QuoteFold(LATEST, expanded = true, {}, Modifier.width(344.dp), deeper = DEEPER)
        }

    /** A short quote that names no one shows whole, under its date, without a toggle. */
    @Test
    fun shortWithoutPerson() =
        compose.screenshot("quote_fold_short") {
            QuoteFold(
                QuotedLevel(null, "On 11 Oct 2026", "Sounds good, see you then.", fullDate = "11 Oct 2026, 17:50"),
                expanded = false,
                {},
                Modifier.width(344.dp),
            )
        }

    /** Right to left, the lines of the quote and of each level in it stand at their right edges. */
    @Test
    fun rightToLeft() =
        compose.screenshot("quote_fold_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuoteFold(LATEST, expanded = true, {}, Modifier.width(344.dp), deeper = DEEPER)
            }
        }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun aFullDateInLargeTextKeepsTheNameAndTheButtonInSight() {
        val quote = QuotedLevel(LATEST.person, "10 Oct", "Yes.", fullDate = "10 Oct 2026, 11:50:12 PM", onPerson = {})
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                OtusTheme { QuoteFold(quote, expanded = false, {}, Modifier.width(300.dp)) }
            }
        }
        compose.onNodeWithContentDescription("Show full date").performClick()
        compose.onNodeWithContentDescription("Show short date").assertIsDisplayed()
        compose.onNodeWithText("Grace Hopper", useUnmergedTree = true).assertIsDisplayed()
    }

    private companion object {
        val LATEST =
            QuotedLevel(
                NamedAvatar("Grace Hopper", DemoPeople.grace),
                "12 Oct",
                "Let's lock it in on Thursday at 10. I booked the big room on the third floor and asked " +
                    "facilities for the projector. Bring the draft plan and the numbers from legal, and " +
                    "we can go through the open questions one by one before lunch.",
            )
        val DEEPER =
            listOf(
                QuotedLevel(
                    NamedAvatar("Ada Lovelace", DemoPeople.ada),
                    "11 Oct",
                    "Can we meet Thursday to settle it?",
                ),
                QuotedLevel(
                    NamedAvatar("Margaret Knuth", DemoPeople.margaret),
                    "10 Oct",
                    "I went through the plan with legal.",
                ),
            )
    }
}
