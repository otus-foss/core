package com.otusfoss.core.designsystem.mail.launch.components

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.brand.AppIconStyle
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The launch animation keeps looping while loading, so each shot pauses the clock at a set time. */
@RunWith(RobolectricTestRunner::class)
class MailLaunchScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rising() = shot("mail_launch_rising", RISING_MILLIS, AppIconStyle.Accent)

    @Test
    fun settled() = shot("mail_launch_settled", SETTLED_MILLIS, AppIconStyle.Accent)

    @Test
    fun settledMonochromeLight() =
        shot(
            "mail_launch_settled_monochrome_light",
            SETTLED_MILLIS,
            AppIconStyle.Monochrome,
            ThemeChoice(ThemeBase.Light).palette,
        )

    private fun shot(
        name: String,
        millis: Long,
        style: AppIconStyle,
        palette: OtusPalette = OtusPalette.Otus,
    ) {
        compose.mainClock.autoAdvance = false
        compose.screenshot(name, act = { mainClock.advanceTimeBy(millis) }, palette = palette) {
            MailLaunch(style, loading = true, onFinished = {}, Modifier.size(240.dp))
        }
    }

    private companion object {
        const val RISING_MILLIS = 900L
        const val SETTLED_MILLIS = 2_900L
    }
}
