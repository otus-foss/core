package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_contacts
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.resources.symbol_newspaper
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.resources.symbol_short_text
import com.otusfoss.core.designsystem.shared.pages.components.pageScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RuleSummaryScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private fun line(
        label: String,
        value: String,
        icon: org.jetbrains.compose.resources.DrawableResource,
        negated: Boolean = false,
    ) = RuleChipLine(label, RuleChipValue(listOf(RuleSegment(value))), icon = icon, negated = negated)

    @Test
    fun summaries() =
        compose.pageScreenshot("rule_summary") {
            Column {
                RuleSummary(
                    listOf(
                        RuleTerm.Test(
                            line("From", "someone in my contacts", Res.drawable.symbol_contacts, negated = true),
                        ),
                        RuleTerm.Test(line("Mailing list", "releases.ruu.by", Res.drawable.symbol_newspaper)),
                    ),
                    any = false,
                    actions = listOf(line("File into", "xjjd / tets", Res.drawable.symbol_folder)),
                    note = "On server",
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
                            line("File into", "Receipts", Res.drawable.symbol_folder),
                            RuleChipLine("Mark read", RuleChipValue(emptyList()), icon = Res.drawable.symbol_check),
                        ),
                    note = "On server",
                    onClick = {},
                )
            }
        }
}
