package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Column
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
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.wideButtonSize
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.shared.input.elements.InputKind
import com.otusfoss.core.designsystem.shared.input.elements.InputNote
import com.otusfoss.core.designsystem.shared.pages.components.PageNote
import com.otusfoss.core.designsystem.shared.pages.elements.ProblemNote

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
    // What went wrong or needs trust was typed before, so it goes with the first change.
    val typed = { change: () -> Unit ->
        change()
        if (state.status is ConnectStatus.Failed || state.status is ConnectStatus.ConfirmHost) state.cancelConnect()
    }
    var found by remember { mutableStateOf<SignInProvider?>(null) }
    // The provider of a sign-in that went on without this screen may be known before the server was asked.
    val offered = listOfNotNull(found, state.provider).firstOrNull { it.isAt(draft, state) }
    state.providers.forEach { ProviderSignIn(it, state, service) }
    Column {
        ServerInput(draft.server, { typed { draft.server = it } }, service, state::checkServer) {
            found = state.providerAt(it)
        }
        FoldingPart(offered) { ProviderSignIn(it, state, service) }
    }
    InputField(
        "Username",
        draft.username,
        { typed { draft.username = it } },
        placeholder = "you@example.com",
        note =
            ConnectFailure.InvalidUsername
                .message(service)
                .takeIf { ':' in draft.username }
                ?.let(::InputNote),
        kind = InputKind.Username,
    )
    val isBesideItsButton = status is ConnectStatus.Failed && state.provider in state.providers + listOfNotNull(offered)
    val problem = (status as? ConnectStatus.Failed)?.takeUnless { isBesideItsButton }?.reason?.message(service)
    Column {
        InputField(
            "Password",
            draft.password,
            { typed { draft.password = it } },
            kind = InputKind.Password,
        )
        // Only a sign-in in the browser names its provider. The words stay while the note folds away.
        val trust = (status as? ConnectStatus.ConfirmHost)?.let { confirmHostMessage(it.host, state.provider == null) }
        FoldingPart(trust) { PageNote(it) }
        FoldingPart(problem) { ProblemNote(it) }
    }
}

/** Whether this is the server typed in [draft], and not a provider that has its own button. */
private fun SignInProvider.isAt(
    draft: ConnectDraft,
    state: AccountsState,
): Boolean = sessionUrl == draft.sessionUrl && this !in state.providers

/**
 * The accent button that signs in with [draft], which waits until the draft is complete. When the server
 * hands the sign-in to another host, it asks to trust that host instead.
 */
@Composable
public fun ConnectButton(
    draft: ConnectDraft,
    state: AccountsState,
    modifier: Modifier = Modifier,
) {
    val untrusted = (state.status as? ConnectStatus.ConfirmHost)?.host
    if (untrusted != null) {
        ActionButton("Trust $untrusted", state::trustHost, modifier.wideButtonSize(), primary = true)
        return
    }
    val connecting = state.status == ConnectStatus.Connecting
    ActionButton(
        if (connecting && state.provider == null) "Connecting…" else "Connect",
        { draft.connect(state) },
        modifier.wideButtonSize(),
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
