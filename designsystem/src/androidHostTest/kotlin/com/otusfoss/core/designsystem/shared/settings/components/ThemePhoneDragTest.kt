package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.SizedWindow
import com.otusfoss.core.designsystem.calendar.month.DESIGN_PHONE
import com.otusfoss.core.designsystem.mail.inbox.components.InboxPhoneScreen
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.sign
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A drag on the theme's phone grows and shrinks it, and scrolls the page once the phone cannot follow. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = DESIGN_PHONE)
class ThemePhoneDragTest {
    @get:Rule
    val compose = createComposeRule()

    private val page = ScrollState(0)
    private lateinit var phone: PhoneExpansion

    @Test
    fun aDragUpOnTheSmallPhoneScrollsThePage() {
        show()
        drag { swipeUp() }
        compose.runOnIdle {
            assertTrue(page.value > 0)
            assertFalse(phone.expanded)
        }
    }

    @Test
    fun aDragDownGrowsThePhoneAndOneUpShrinksItBeforeThePageScrolls() {
        show()
        drag { swipeDown() }
        compose.runOnIdle {
            assertTrue(phone.expanded)
            assertEquals(0, page.value)
        }
        drag { swipeUp(startY = bottom, endY = bottom - viewConfiguration.touchSlop - 2 * phone.reach / 3) }
        compose.runOnIdle {
            assertFalse(phone.expanded)
            assertEquals(0, page.value)
        }
    }

    @Test
    fun aDragDownBringsTheScrolledPageBackAndThenGrowsThePhone() {
        show()
        drag { swipeUp() }
        val scrolled = compose.runOnIdle { page.value }

        drag { pull(scrolled / 2f) }
        compose.runOnIdle {
            assertTrue(page.value in 1 until scrolled, "the page is at ${page.value} of $scrolled")
            assertEquals(0f, phone.progress.value)
        }

        drag { pull(page.value + 2 * phone.reach / 3) }
        compose.runOnIdle {
            assertEquals(0, page.value)
            assertTrue(phone.expanded)
        }
    }

    @Test
    fun aPhoneGrownFromAScrolledPageIsNoTaller() {
        show()
        val reach = compose.runOnIdle { phone.reach }
        drag { swipeUp() }
        drag { pull(page.value + 2 * reach / 3) }
        compose.runOnIdle { assertEquals(reach, phone.reach) }
    }

    @Test
    @Config(qualifiers = "w892dp-h412dp-land-xxhdpi")
    fun aPhoneThatFillsAWideScreenScrollsAwayAndBack() {
        show()
        drag { pull(-height / 2f) }
        val scrolled = compose.runOnIdle { page.value }
        assertTrue(scrolled > 0)
        drag { pull(scrolled.toFloat()) }
        compose.runOnIdle { assertEquals(0, page.value) }
    }

    @Test
    fun aWindowOfAnotherSizeStartsWithTheSmallPhone() {
        val window = SizedWindow()
        show(window)
        drag { swipeDown() }
        compose.runOnIdle { assertTrue(phone.expanded) }

        window.containerSize = IntSize(2400, 1080)

        compose.runOnIdle { assertFalse(phone.expanded) }
    }

    /** Drags down by [pixels], or up, and holds still before letting go, so nothing flings on. */
    private fun TouchInjectionScope.pull(pixels: Float) {
        down(center)
        moveBy(Offset(0f, pixels.sign * viewConfiguration.touchSlop))
        repeat(PULL_STEPS) { moveBy(Offset(0f, pixels / PULL_STEPS)) }
        advanceEventTime(viewConfiguration.longPressTimeoutMillis)
        up()
    }

    private fun drag(gesture: TouchInjectionScope.() -> Unit) {
        compose.onNodeWithContentDescription("Preview of the app in this theme").performTouchInput(gesture)
    }

    private fun show(window: WindowInfo? = null) =
        compose.setContent {
            CompositionLocalProvider(LocalWindowInfo provides (window ?: LocalWindowInfo.current)) {
                OtusTheme {
                    WithBackDispatcher {
                        phone = rememberPhoneExpansion()
                        Column(Modifier.fillMaxSize().verticalScroll(page)) {
                            ThemePhonePreview(OtusPalette.Otus, phone) { InboxPhoneScreen(OtusPalette.Otus, phone) }
                            Box(Modifier.fillMaxWidth().height(BELOW))
                        }
                    }
                }
            }
        }

    private companion object {
        /** Enough under the phone for the page to scroll on every screen here. */
        val BELOW = 1000.dp
        const val PULL_STEPS = 20
    }
}
