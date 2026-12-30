package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.SignInProvider
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.DemoAccounts
import com.otusfoss.core.accounts.presentation.DemoAccounts.mail
import com.otusfoss.core.accounts.presentation.DemoSignIns
import com.otusfoss.core.accounts.screenshot.screenshot
import com.otusfoss.core.accounts.screenshot.waitForServerCheck
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The sign-in form with Fastmail and a server that offers sign-in in the browser. */
@RunWith(RobolectricTestRunner::class)
class ProviderSignInScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun providers() = shot("provider_sign_in", state())

    @Test
    fun providersLight() = shot("provider_sign_in_light", state(), ThemeChoice(ThemeBase.Light).palette)

    @Test
    fun providersBlack() = shot("provider_sign_in_black", state(), ThemeChoice(ThemeBase.Black).palette)

    @Test
    fun waitingForTheBrowser() {
        shot("provider_sign_in_waiting", state(DemoSignIns.fastmail))
        compose.onNodeWithText("Waiting for the browser…").assertIsNotEnabled()
        compose.onNodeWithText("Connect").assertIsEnabled()
    }

    @Test
    fun failed() {
        shot("provider_sign_in_failed", state(DemoSignIns.fastmail, ConnectFailure.SignInDenied))
        compose.onNodeWithText("Try again").assertIsEnabled()
        compose.onNodeWithText("Connect").assertIsEnabled()
    }

    @Test
    fun serverFailed() = shot("provider_sign_in_server_failed", state(DemoSignIns.server, ConnectFailure.ClientRefused))

    @Test
    fun largeTextRightToLeft() =
        compose.screenshot("provider_sign_in_large_text_rtl", act = { waitForServerCheck() }) {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) { Form(state(DemoSignIns.fastmail, ConnectFailure.SignInExpired)) }
        }

    private fun state(
        provider: SignInProvider? = null,
        failure: ConnectFailure? = null,
    ) = DemoAccounts.state(signIns = DemoSignIns(failure)).apply { provider?.let(::signIn) }

    private fun shot(
        name: String,
        state: AccountsState,
        palette: OtusPalette = OtusPalette.Otus,
    ) = compose.screenshot(name, act = { waitForServerCheck() }, palette) { Form(state) }

    @Composable
    private fun Form(state: AccountsState) {
        val draft = remember { ConnectDraft("mail.example.org", "ada@example.org").apply { password = "secret" } }
        Column(Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap)) {
            ConnectAccountFields(draft, state, mail)
            ConnectButton(draft, state)
        }
    }
}
