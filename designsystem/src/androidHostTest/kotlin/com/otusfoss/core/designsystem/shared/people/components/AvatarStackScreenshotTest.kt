package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AvatarStackScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun onePersonWithName() =
        compose.screenshot("avatar_stack_one") { AvatarStack(listOf(DemoPeople.ada), label = "Ada") }

    @Test
    fun overLimitWithCount() = compose.screenshot("avatar_stack_many") { AvatarStack(DemoPeople.all, label = "+1") }

    @Test
    fun silent() = compose.screenshot("avatar_stack_silent") { SilentAvatarStack(DemoPeople.all, 32.dp) }

    @Test
    fun chip() =
        compose.screenshot("avatar_stack_chip") {
            AvatarStackChip(DemoPeople.all.take(2), "Ada", "Ada and Grace", {})
        }

    @Test
    fun chipWithDetail() =
        compose.screenshot("avatar_stack_chip_detail") {
            AvatarStackChip(DemoPeople.all, "+1", "Ada and 4 others", {}, detail = "12")
        }
}
