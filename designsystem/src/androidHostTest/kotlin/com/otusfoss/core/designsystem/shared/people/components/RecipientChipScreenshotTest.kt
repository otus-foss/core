package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RecipientChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun chips() =
        compose.screenshot("recipient_chip") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RecipientChip(Recipient("Mira", DemoPeople.mira.avatar, "Mira Chen"), {})
                RecipientChip(Recipient("tomas@example.com", DemoPeople.tomas.avatar, "tomas@example.com"), {})
            }
        }
}
