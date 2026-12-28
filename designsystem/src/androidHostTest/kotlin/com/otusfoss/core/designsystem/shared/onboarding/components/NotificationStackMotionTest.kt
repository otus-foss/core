package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.motion.Motion
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertTrue

/** The stack with Android's animations removed, on a host that lets its arrivals run. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NotificationStackMotionTest {
    private val removed =
        object : MotionDurationScale {
            override val scaleFactor = 0f
        }

    private val endless =
        object : InfiniteAnimationPolicy {
            override suspend fun <R> onInfiniteOperation(block: suspend () -> R): R = block()
        }

    @get:Rule
    val compose = createComposeRule(removed + endless)

    @Test
    fun theStackRestsOnItsFirstNotification() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            OtusTheme {
                NotificationStack(List(4) { ExampleNotification("Sender $it", "Message $it") }) {}
            }
        }
        compose.mainClock.advanceTimeBy(100)
        val first = compose.onRoot().captureToImage().asAndroidBitmap()

        // One stay covers both opening drops. Longer could bring the same card round to the front again.
        compose.mainClock.advanceTimeBy(Motion.NOTIFICATION_STAY_MILLIS)

        assertTrue(first.sameAs(compose.onRoot().captureToImage().asAndroidBitmap()))
    }
}
