package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.pages.components.pageScreenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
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
    ) = RuleChipLine(label, RuleChipValue(listOf(RuleSegment(value))))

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
                        line("From", "someone not in my contacts"),
                    ),
                    RuleTerm.Test(line("Mailing list", "releases.ruu.by")),
                ),
                any = false,
                actions = listOf(line("File into", "xjjd / tets")),
                onClick = {},
            )
            RuleSummary(
                listOf(
                    RuleTerm.Group(
                        listOf(
                            line("From", "ada@example.org"),
                            line("From", "grace@example.org"),
                        ),
                        any = true,
                    ),
                    RuleTerm.Test(
                        RuleChipLine(
                            "Subject",
                            RuleChipValue(
                                listOf(RuleSegment("contains ", RuleSegmentStyle.Dim), RuleSegment("invoice")),
                            ),
                        ),
                    ),
                ),
                any = false,
                actions =
                    listOf(
                        line("File into", "Receipts"),
                        RuleChipLine("Mark read", RuleChipValue(emptyList())),
                    ),
                onClick = {},
            )
            RuleSummary(
                listOf(
                    RuleTerm.Test(line("Subject", "\"urgent\"")),
                    RuleTerm.Test(line("Subject", "\"asap\"")),
                    RuleTerm.Test(
                        line(
                            "From",
                            "quarterly-billing-notifications@subdomain.example.org",
                        ),
                    ),
                ),
                any = true,
                actions = listOf(line("Notify", "With priority")),
                note = "On this phone",
                onClick = {},
            )
        }
    }
}
