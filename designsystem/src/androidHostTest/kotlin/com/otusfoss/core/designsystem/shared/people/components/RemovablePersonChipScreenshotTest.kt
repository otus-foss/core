package com.otusfoss.core.designsystem.shared.people.components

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
class RemovablePersonChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // A long name ends in an ellipsis before the ✕.
    @Test
    fun chips() =
        compose.screenshot("removable_person_chip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RemovablePersonChip(Recipient("Grace Hopper", DemoPeople.grace, "Grace Hopper"), {})
                RemovablePersonChip(
                    Recipient("Margaret Hamilton-Lovelace", DemoPeople.margaret, "Margaret Hamilton-Lovelace"),
                    {},
                )
            }
        }
}
