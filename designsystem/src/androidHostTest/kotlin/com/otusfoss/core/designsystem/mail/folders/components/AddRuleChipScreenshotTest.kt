package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AddRuleChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Under a rule chip, so its plus and label line up with the chip's avatar and value. */
    @Test
    fun underARule() =
        compose.screenshot("add_rule_chip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RuleChip(
                    RuleChipLine("From", RuleChipValue(listOf(RuleSegment("@acme.example"))), avatar = DemoPeople.ada),
                )
                AddRuleChip("Add rule", {})
            }
        }
}
