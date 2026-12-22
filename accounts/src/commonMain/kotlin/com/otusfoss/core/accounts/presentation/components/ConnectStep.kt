package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.TextLink
import com.otusfoss.core.designsystem.shared.input.elements.isKeyboardUp
import com.otusfoss.core.designsystem.shared.onboarding.components.OnboardingStepBody
import com.otusfoss.core.designsystem.shared.pages.elements.isShortWindow
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.rows.components.DockSide

/**
 * The first run's sign-in, which it cannot go on without, with one tap when [otherApp] has the
 * account. A successful sign-in moves on by itself; coming back here with an account connected
 * offers Continue as well. The other app's accounts and the link to [providersSheet], which says
 * which servers work, hide while the keyboard is up. The page asks for the accounts with
 * `accounts.offers.load()`.
 */
@Composable
public fun ColumnScope.ConnectStep(
    accounts: AccountsState,
    service: AccountService,
    otherApp: String,
    avatar: @Composable (OfferedAccount) -> ChipAvatar,
    providersSheet: @Composable (onDismiss: () -> Unit) -> Unit,
    onNext: () -> Unit,
) {
    var providers by rememberSaveable { mutableStateOf(false) }
    val draft = rememberConnectDraft()
    val typing = isKeyboardUp()
    // In a short window the footer would leave the fields no room.
    val short = isShortWindow()
    LaunchedEffect(accounts.status) {
        if (accounts.status is ConnectStatus.Connected) onNext()
    }
    OnboardingStepBody(
        "Connect your account",
        footer = {
            // While typing, the footer holds only the button, so it does not crowd the fields.
            if (!typing && !short) OfferedAccountsAction(draft, accounts, otherApp, DockSide.Bottom, avatar)
            ConnectButton(draft, accounts)
            if (accounts.accounts.isNotEmpty()) ActionButton("Continue", onNext, Modifier.fillMaxWidth())
            if (!typing) TextLink(PROVIDERS_LABEL, { providers = true }, Modifier.align(Alignment.CenterHorizontally))
        },
    ) {
        // The bar leads there, so the button shows without scrolling.
        if (short) OfferedAccountsAction(draft, accounts, otherApp, DockSide.Top, avatar)
        ConnectAccountFields(draft, accounts, service)
    }
    if (providers) providersSheet { providers = false }
}
