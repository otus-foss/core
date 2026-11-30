package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PersonRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rows() =
        compose.screenshot("person_row") {
            Column(Modifier.width(340.dp)) {
                PersonRow("Mira Chen", "mira@example.com", {}) { PersonAvatar(DemoPeople.mira.avatar, 40.dp) }
                PersonRow("ada@example.org", "No signature", {}, missing = true) { PersonAvatar(DemoPeople.ada, 40.dp) }
                PersonRow(
                    "Margaret Hamilton-Lovelace of the Analytical Engine",
                    "margaret.hamilton@analytical-engine.example.com",
                    {},
                ) { PersonAvatar(DemoPeople.margaret, 40.dp) }
            }
        }
}
