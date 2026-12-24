package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AddRuleChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Under a rule's card, as wide as it, with its plus in line with the card's "If". */
    @Test
    fun underARule() =
        compose.screenshot("add_rule_chip") {
            val from = RuleChipLine("From", RuleChipValue(listOf(RuleSegment("@acme.example"))))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RuleSummary(listOf(RuleTerm.Test(from)), any = false, actions = listOf(from))
                AddRuleChip("Add rule", {})
            }
        }

    /** The rule editor's pills, the last one too long for its row. */
    @Test
    fun editorChips() =
        compose.screenshot("rule_chips") {
            Column {
                RuleChip(RuleChipLine("Subject", RuleChipValue(CONTAINS)), {})
                RuleChip(RuleChipLine("Flag", RuleChipValue(emptyList())), {})
                RuleChip(RuleChipLine("From", RuleChipValue(listOf(RuleSegment(LONG_ADDRESS)))), {})
            }
        }

    private companion object {
        val CONTAINS = listOf(RuleSegment("contains ", RuleSegmentStyle.Dim), RuleSegment("receipt"))
        const val LONG_ADDRESS = "quarterly-billing-notifications@subdomain.example.org"
    }
}
