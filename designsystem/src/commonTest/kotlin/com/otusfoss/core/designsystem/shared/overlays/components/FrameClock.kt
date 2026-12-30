package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.MonotonicFrameClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope

/** Draws a frame every 16 ms of the test's own time, for animations that run without a composition. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.frameClock(): MonotonicFrameClock =
    object : MonotonicFrameClock {
        override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
            delay(16)
            return onFrame(testScheduler.currentTime * 1_000_000)
        }
    }
