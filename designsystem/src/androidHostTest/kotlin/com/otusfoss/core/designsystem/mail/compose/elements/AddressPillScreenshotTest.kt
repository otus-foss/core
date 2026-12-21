package com.otusfoss.core.designsystem.mail.compose.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AddressPillScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** A short address, and a long one that fades out at the label's width while its choice is open. */
    @Test
    fun shortAndLong() =
        compose.screenshot("address_pill") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AddressPill("ada@example.org", "From ada@example.org", {}) {
                    PersonAvatar(DemoPeople.ada, ControlTokens.chipAvatarSize)
                }
                AddressPill(
                    "ada.lovelace.analytical.engine@example.org",
                    "From ada.lovelace.analytical.engine@example.org",
                    {},
                    expanded = true,
                ) { PersonAvatar(DemoPeople.ada, ControlTokens.chipAvatarSize) }
            }
        }
}
