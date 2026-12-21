package com.otusfoss.core.accounts.screenshot

import androidx.compose.ui.test.junit4.ComposeContentTestRule

/** Lets the server field's check run, which starts a moment after the last keystroke. */
internal fun ComposeContentTestRule.waitForServerCheck() {
    mainClock.advanceTimeBy(SERVER_CHECK_WAIT_MILLIS)
    waitForIdle()
}

private const val SERVER_CHECK_WAIT_MILLIS = 1_000L
