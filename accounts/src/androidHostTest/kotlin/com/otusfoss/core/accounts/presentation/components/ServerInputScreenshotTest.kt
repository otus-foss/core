package com.otusfoss.core.accounts.presentation.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.accounts.presentation.DemoAccounts
import com.otusfoss.core.accounts.screenshot.screenshot
import com.otusfoss.core.accounts.screenshot.waitForServerCheck
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The server field before and after the server answers whether it speaks JMAP. */
@RunWith(RobolectricTestRunner::class)
class ServerInputScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun empty() = shot("server_input_empty", "")

    @Test
    fun jmapServer() = shot("server_input_valid", "mail.example.org")

    @Test
    fun noJmapServer() = shot("server_input_not_jmap", "nojmap.example.org")

    @Test
    fun notAnAddress() = shot("server_input_invalid", "not a server")

    private fun shot(
        name: String,
        server: String,
    ) {
        val state = DemoAccounts.state()
        compose.screenshot(name, act = {
            waitForServerCheck()
        }) { ServerInput(server, {}, DemoAccounts.mail, state::checkServer) }
    }
}
