package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.brand_mail_icon_green
import com.otusfoss.core.designsystem.resources.brand_mail_icon_otus_blue
import com.otusfoss.core.designsystem.resources.brand_mail_icon_pink
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.jetbrains.compose.resources.painterResource
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class IconChoiceScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val icons =
        listOf(
            "Otus blue" to Res.drawable.brand_mail_icon_otus_blue,
            "Green" to Res.drawable.brand_mail_icon_green,
            "A very long icon name" to Res.drawable.brand_mail_icon_pink,
        )

    @Test
    fun grid() =
        compose.screenshot("icon_choice") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                icons.forEachIndexed { index, (label, icon) ->
                    IconChoice(label, selected = index == 0, {}, Modifier.width(96.dp)) {
                        Image(painterResource(icon), contentDescription = null, Modifier.size(56.dp))
                    }
                }
            }
        }
}
