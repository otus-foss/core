package com.otusfoss.core.designsystem.shared.people.components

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
class FeaturedAvatarsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun three() =
        compose.screenshot("featured_avatars") {
            FeaturedAvatars(
                listOf(
                    FeaturedAvatar("Mira", DemoPeople.mira.avatar, onClick = {}),
                    FeaturedAvatar("Tomas", DemoPeople.tomas.avatar),
                    FeaturedAvatar("Lena", DemoPeople.lena.avatar),
                ),
                Modifier.width(340.dp),
            )
        }

    // Too many for the row: the faces share its width, and long labels end in an ellipsis.
    @Test
    fun crowded() =
        compose.screenshot("featured_avatars_crowded") {
            FeaturedAvatars(
                listOf(DemoPeople.mira, DemoPeople.tomas, DemoPeople.lena, DemoPeople.sam, DemoPeople.noor).map {
                    FeaturedAvatar(it.name, it.avatar)
                },
                Modifier.width(340.dp),
            )
        }
}
