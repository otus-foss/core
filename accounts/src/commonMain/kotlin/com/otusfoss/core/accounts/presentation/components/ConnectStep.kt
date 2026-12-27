package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.TextLink
import com.otusfoss.core.designsystem.shared.controls.elements.wideButtonSize
import com.otusfoss.core.designsystem.shared.input.elements.isKeyboardUp
import com.otusfoss.core.designsystem.shared.onboarding.components.OnboardingStepBody
import com.otusfoss.core.designsystem.shared.pages.elements.isShortWindow
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.rows.components.DockSide
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * The first run's sign-in, which it cannot go on without, with one tap when [otherApp] has the
 * account. A successful sign-in moves on by itself; coming back here with an account connected
 * offers Continue as well. The other app's accounts and the link to [providersSheet], which says
 * which servers work, hide while the keyboard is up or another host waits to be trusted. The page
 * asks for the accounts with `accounts.offers.load()`.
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
    val asksToTrust = accounts.status is ConnectStatus.ConfirmHost
    // While typing or answering, the footer holds only what that needs.
    val onlySignIn = isKeyboardUp() || asksToTrust
    // A short window, or a card of many accounts, would leave the fields no room in the footer.
    val offered = accounts.offers.accounts.size
    val cardHeight = OnboardingTokens.offerHeight * offered + ActionBarTokens.height
    val crowded = isShortWindow(taken = if (offered > 1) cardHeight else 0.dp)
    LaunchedEffect(accounts.status) {
        if (accounts.status is ConnectStatus.Connected) onNext()
    }
    OnboardingStepBody(
        "Connect your account",
        footer = {
            if (!onlySignIn) {
                OfferedAccountsAction(draft, accounts, otherApp, DockSide.Bottom, shown = !crowded, avatar)
            }
            ConnectButton(draft, accounts)
            if (asksToTrust) {
                ActionButton("Cancel", accounts::cancelConnect, Modifier.wideButtonSize())
            } else if (accounts.accounts.isNotEmpty()) {
                ActionButton("Continue", onNext, Modifier.wideButtonSize())
            }
            if (!onlySignIn) {
                TextLink(
                    PROVIDERS_LABEL,
                    { providers = true },
                    Modifier.align(Alignment.CenterHorizontally),
                )
            }
        },
    ) {
        // The card and the fields share one width.
        Column(
            Modifier.padding(horizontal = PageTokens.floatInset - PageTokens.pageInset),
            verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap),
        ) {
            // The bar leads there, so the button shows without scrolling. The card is here before it shows,
            // so that it unfolds when the accounts arrive.
            if (!asksToTrust) OfferedAccountsAction(draft, accounts, otherApp, DockSide.Top, shown = crowded, avatar)
            Column(
                Modifier.padding(top = SheetTokens.fieldTop),
                verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
            ) { ConnectAccountFields(draft, accounts, service) }
        }
    }
    if (providers) providersSheet { providers = false }
}
