package com.otusfoss.core.designsystem.calendar.brand.elements

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class CalendarAppIconScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun icon() = compose.screenshot("calendar_app_icon") { CalendarAppIcon() }
}
