package com.otusfoss.core.designsystem.shared.forms.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** A message's lines of people as written, with an unfinished address, and folded. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h800dp-xhdpi")
class RecipientLineScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private fun person(
        name: String,
        initials: String,
    ) = Recipient(name, ChipAvatar(initials, 1), name)

    private fun show(
        name: String,
        palette: OtusPalette,
    ) = compose.screenshot(name, palette = palette) {
        OnPage(width = 412.dp) {
            RecipientLine("To", listOf(person("Grace Hopper", "GH")), AddressInput("", {}, {}, {}), {})
            RecipientLine(
                "Cc",
                listOf(person("Ada Lovelace", "AL")),
                AddressInput("mara@", {}, {}, {}),
                {},
                problem = "Finish this address to send",
            )
            FoldedRecipients("To", "Grace, Ada and 3 others", {})
            FoldedRecipients("To", "Grace Hopper, Ada Lovelace and 12 others", {}, hidden = "1 in Bcc")
        }
    }

    @Test
    fun dark() = show("recipient_lines", OtusPalette.Otus)

    @Test
    fun light() = show("recipient_lines_light", ThemeChoice(ThemeBase.Light).palette)
}
