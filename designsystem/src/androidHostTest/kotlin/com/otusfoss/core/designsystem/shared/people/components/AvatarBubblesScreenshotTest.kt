package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.gradientPng
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.elements.decodeImage
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AvatarBubblesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aFewPeople() = compose.screenshot("avatar_bubbles") { OnPage { AvatarBubbles(people) } }

    @Test
    fun rightToLeft() =
        compose.screenshot("avatar_bubbles_rtl") {
            OnPage(direction = LayoutDirection.Rtl) { AvatarBubbles(people) }
        }

    @Test
    fun loading() = compose.screenshot("avatar_bubbles_loading") { OnPage { LoadingBubbles() } }

    private companion object {
        val people =
            listOf(DemoPeople.ada, DemoPeople.grace, DemoPeople.linus, DemoPeople.margaret, DemoPeople.edsger)
                .zip(listOf(740, 120, 31, 4, 1)) { person, weight ->
                    AvatarBubble(person.initials, person.initials, weight, photo.takeIf { weight > 100 }) {}
                }
        val photo get() = decodeImage(gradientPng(), maxSize = 256)
    }
}
