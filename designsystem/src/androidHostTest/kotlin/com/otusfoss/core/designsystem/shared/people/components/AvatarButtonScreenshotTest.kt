package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AvatarButtonScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // A small avatar keeps a 48 dp target; a large one is its own size.
    @Test
    fun sizes() =
        compose.screenshot("avatar_button_sizes") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AvatarButton(DemoPeople.ada, 24.dp, "Ada Lovelace", onClick = {})
                AvatarButton(DemoPeople.grace, 40.dp, "Grace Hopper", onClick = null)
                AvatarButton(DemoPeople.linus, 64.dp, "Linus Torvalds", onClick = {})
            }
        }
}
