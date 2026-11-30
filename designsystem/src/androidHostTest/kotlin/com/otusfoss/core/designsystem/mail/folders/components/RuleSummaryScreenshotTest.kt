package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_contacts
import com.otusfoss.core.designsystem.resources.symbol_drive_file_move
import com.otusfoss.core.designsystem.resources.symbol_newspaper
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.resources.symbol_short_text
import com.otusfoss.core.designsystem.shared.pages.components.pageScreenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.jetbrains.compose.resources.DrawableResource
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RuleSummaryScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private fun line(
        label: String,
        value: String,
        icon: DrawableResource,
    ) = RuleChipLine(label, RuleChipValue(listOf(RuleSegment(value))), icon = icon)

    @Test
    fun summaries() = compose.pageScreenshot("rule_summary") { Summaries() }

    @Test
    fun summariesLight() =
        compose.pageScreenshot("rule_summary_light", palette = ThemeChoice(ThemeBase.Light).palette) { Summaries() }

    @Composable
    private fun Summaries() {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RuleSummary(
                listOf(
                    RuleTerm.Test(
                        line("From", "someone not in my contacts", Res.drawable.symbol_contacts),
                    ),
                    RuleTerm.Test(line("Mailing list", "releases.ruu.by", Res.drawable.symbol_newspaper)),
                ),
                any = false,
                actions = listOf(line("File into", "xjjd / tets", Res.drawable.symbol_drive_file_move)),
                onClick = {},
            )
            RuleSummary(
                listOf(
                    RuleTerm.Group(
                        listOf(
                            line("From", "ada@example.org", Res.drawable.symbol_person),
                            line("From", "grace@example.org", Res.drawable.symbol_person),
                        ),
                        any = true,
                    ),
                    RuleTerm.Test(line("Subject", "\"invoice\"", Res.drawable.symbol_short_text)),
                ),
                any = false,
                actions =
                    listOf(
                        line("File into", "Receipts", Res.drawable.symbol_drive_file_move),
                        RuleChipLine("Mark read", RuleChipValue(emptyList()), icon = Res.drawable.symbol_check),
                    ),
                onClick = {},
            )
            RuleSummary(
                listOf(
                    RuleTerm.Test(line("Subject", "\"urgent\"", Res.drawable.symbol_short_text)),
                    RuleTerm.Test(line("Subject", "\"asap\"", Res.drawable.symbol_short_text)),
                    RuleTerm.Test(
                        line(
                            "From",
                            "quarterly-billing-notifications@subdomain.example.org",
                            Res.drawable.symbol_person,
                        ),
                    ),
                ),
                any = true,
                actions = listOf(line("Notify", "With priority", Res.drawable.symbol_notifications)),
                note = "On this phone",
                onClick = {},
            )
        }
    }
}
