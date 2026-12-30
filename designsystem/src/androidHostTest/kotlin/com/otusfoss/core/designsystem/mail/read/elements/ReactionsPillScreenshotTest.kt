package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.dates.elements.DatePill
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ReactionsPillScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun reactions() = compose.screenshot("reactions_pill") { Pills() }

    @Test
    fun reactionsLight() =
        compose.screenshot("reactions_pill_light", palette = ThemeChoice(ThemeBase.Light).palette) { Pills() }

    /** Beside the date, as the Read view's header shows them: one person's reaction, then several. */
    @Composable
    private fun Pills() {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap)) {
            DatePill("Yesterday", "Yesterday at 09:30", onClick = {})
            ReactionsPill(listOf("👍"), "Grace", "Grace reacted with 👍", onClick = {})
            ReactionsPill(listOf("❤️", "🎉"), "3", "Ada and Grace reacted with ❤️. Radia reacted with 🎉", onClick = {})
        }
    }
}
