package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.SignInProvider
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.accounts.presentation.confirmHostMessage
import com.otusfoss.core.accounts.presentation.message
import com.otusfoss.core.designsystem.shared.controls.components.ButtonPair
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.shared.input.elements.InputKind
import com.otusfoss.core.designsystem.shared.input.elements.InputNote
import com.otusfoss.core.designsystem.shared.pages.components.PageNote

/**
 * Sign-in with each provider the build knows, then the server, username, and password fields of
 * [draft]. A server that offers sign-in in the browser adds its own button. Last comes what came of the last sign-in
 * through [state]: why it failed, or the question whether to trust another host. The fields clear
 * once the account is connected.
 */
@Composable
public fun ConnectAccountFields(
    draft: ConnectDraft,
    state: AccountsState,
    service: AccountService,
) {
    val status = state.status
    LaunchedEffect(status) {
        if (status is ConnectStatus.Connected) draft.clear()
    }
    var found by remember { mutableStateOf<SignInProvider?>(null) }
    // The provider of a sign-in that went on without this screen may be known before the server was asked.
    val offered = listOfNotNull(found, state.provider).firstOrNull { it.isAt(draft, state) }
    state.providers.forEach { ProviderSignIn(it, state, service) }
    Column {
        ServerInput(draft.server, { draft.server = it }, service, state::checkServer) { found = state.providerAt(it) }
        FoldingPart(offered) { ProviderSignIn(it, state, service) }
    }
    InputField(
        "Username",
        draft.username,
        { draft.username = it },
        placeholder = "you@example.com",
        note =
            ConnectFailure.InvalidUsername
                .message(service)
                .takeIf { ':' in draft.username }
                ?.let(::InputNote),
        kind = InputKind.Username,
    )
    InputField(
        "Password",
        draft.password,
        { draft.password = it },
        kind = InputKind.Password,
    )
    val isBesideItsButton = status is ConnectStatus.Failed && state.provider in state.providers + listOfNotNull(offered)
    when {
        status is ConnectStatus.ConfirmHost -> ConfirmHostPrompt(status.host, state)
        !isBesideItsButton -> statusText(status, service)?.let { PageNote(it) }
    }
}

/** Whether this is the server typed in [draft], and not a provider that has its own button. */
private fun SignInProvider.isAt(
    draft: ConnectDraft,
    state: AccountsState,
): Boolean = sessionUrl == draft.sessionUrl && this !in state.providers

/** The accent button that signs in with [draft], which waits until the draft is complete. */
@Composable
public fun ConnectButton(
    draft: ConnectDraft,
    state: AccountsState,
    modifier: Modifier = Modifier,
) {
    val connecting = state.status == ConnectStatus.Connecting
    ActionButton(
        if (connecting && state.provider == null) "Connecting…" else "Connect",
        { draft.connect(state) },
        modifier.fillMaxWidth(),
        primary = true,
        enabled = draft.ready && !connecting,
    )
}

/** The fields with the Connect button right below them, for a sheet that has no footer of its own. */
@Composable
public fun ConnectAccountForm(
    state: AccountsState,
    service: AccountService,
) {
    val draft = rememberConnectDraft()
    ConnectAccountFields(draft, state, service)
    ConnectButton(draft, state)
}

@Composable
private fun ConfirmHostPrompt(
    host: String,
    state: AccountsState,
) {
    PageNote(confirmHostMessage(host))
    ButtonPair(UiAction("Cancel", onClick = state::cancelConnect), UiAction("Trust $host", onClick = state::trustHost))
}

private fun statusText(
    status: ConnectStatus,
    service: AccountService,
): String? =
    when (status) {
        ConnectStatus.Idle, ConnectStatus.WaitingForBrowser, ConnectStatus.Connecting -> null
        is ConnectStatus.Connected -> "Connected ${status.name}."
        is ConnectStatus.Failed -> status.reason.message(service)
        is ConnectStatus.ConfirmHost -> confirmHostMessage(status.host)
    }
