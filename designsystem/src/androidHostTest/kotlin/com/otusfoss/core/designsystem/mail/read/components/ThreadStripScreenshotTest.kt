package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Column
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
class ThreadStripScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Few enough earlier messages to show as rows. */
    @Test
    fun rows() =
        compose.screenshot("thread_strip_rows") {
            ThreadStrip(
                DemoRead.thread.take(2),
                "2 earlier messages",
                "Latest from Grace Hopper",
                {},
                Modifier.width(344.dp),
            )
        }

    /** More fold into one row of avatars and the summary. */
    @Test
    fun summary() =
        compose.screenshot("thread_strip_summary") {
            ThreadStrip(DemoRead.thread, "5 earlier messages", "Latest from Grace Hopper", {}, Modifier.width(344.dp))
        }

    @Test
    fun messageRows() =
        compose.screenshot("thread_message_rows") {
            Column(Modifier.width(344.dp)) { DemoRead.thread.take(3).forEach { ThreadMessageRow(it) } }
        }
}
