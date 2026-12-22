package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RemovablePersonChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // A long name fades out before the ✕.
    @Test
    fun chips() = record("removable_person_chip")

    @Test
    @Config(fontScale = 2f)
    fun largeTextGrowsTheChips() = record("removable_person_chip_large_text")

    private fun record(name: String) =
        compose.screenshot(name) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RemovablePersonChip(Recipient("Grace Hopper", DemoPeople.grace, "Grace Hopper"), {})
                RemovablePersonChip(
                    Recipient("Margaret Hamilton-Lovelace", DemoPeople.margaret, "Margaret Hamilton-Lovelace"),
                    {},
                )
            }
        }
}
