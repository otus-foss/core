package com.otusfoss.core.accounts.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.presentation.AccountAvatars
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.accounts.presentation.components.AddressAvatars
import com.otusfoss.core.accounts.presentation.components.ConnectAccountForm
import com.otusfoss.core.accounts.presentation.components.ConnectedAccountRow
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.wideButtonSize
import com.otusfoss.core.designsystem.shared.overlays.components.ConfirmDialog
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetFieldInset
import com.otusfoss.core.designsystem.shared.pages.components.PageNote
import com.otusfoss.core.designsystem.shared.pages.components.Subpage
import com.otusfoss.core.designsystem.shared.pages.elements.ProblemNote
import com.otusfoss.core.designsystem.shared.settings.components.SettingsSection
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * Connected JMAP accounts, the [avatars] of their addresses, and a form that verifies a new account
 * before saving it. [avatarEditor] edits the avatar of one address of an account, or of every address
 * of the accounts when it is null. [avatarsNote] says where the app shows the avatars. [accountRows]
 * adds the app's own rows under each account, such as sender names. [removalLoss] says what removing
 * an account would lose, such as "1 unsent message will be lost.", which the question before it shows
 * alone; null when there is nothing.
 */
@Composable
public fun AccountSetupScreen(
    state: AccountsState,
    avatars: AccountAvatars,
    avatarEditor: @Composable (accounts: List<ConnectedAccount>, email: String?, onDismiss: () -> Unit) -> Unit,
    title: String,
    service: AccountService,
    onBack: () -> Unit,
    avatarsNote: String? = null,
    removalLoss: suspend (ConnectedAccount) -> String? = { null },
    accountRows: @Composable (ConnectedAccount) -> Unit = {},
) {
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    var editingEvery by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.status) {
        if (state.status is ConnectStatus.Connected) adding = false
    }
    LaunchedEffect(state.accounts) { avatars.load(state.accounts) }
    // Until the accounts are known, there is nothing to add one to.
    val connect: (@Composable ColumnScope.() -> Unit)? =
        if (state.accounts.isEmpty() && (state.loading || state.storageError != null)) {
            null
        } else {
            {
                AccountsFooter {
                    state.cancelConnect()
                    adding = true
                }
            }
        }
    Subpage(title, onBack, footer = connect) {
        ConnectedAccounts(state, avatars, onRemove = { removing = it }, accountRows)
        AddressAvatars(
            state.accounts,
            avatars,
            avatarsNote,
            onEdit = { account, email -> editing = account to email },
            onEditEvery = { editingEvery = true },
        )
    }
    editing?.let { (accountId, email) ->
        state.accounts.firstOrNull { it.id == accountId }?.let { account ->
            avatarEditor(listOf(account), email) { editing = null }
        }
    }
    if (editingEvery) avatarEditor(state.accounts, null) { editingEvery = false }
    if (adding) {
        AddAccountSheet(state, service) {
            state.cancelConnect()
            adding = false
        }
    }
    state.accounts.firstOrNull { it.id == removing }?.let { account ->
        RemoveAccountDialog(account, service, removalLoss, { state.remove(account.id) }) { removing = null }
    }
}

/** Asks before [account] goes, once [removalLoss] has said what would be lost with it. */
@Composable
private fun RemoveAccountDialog(
    account: ConnectedAccount,
    service: AccountService,
    removalLoss: suspend (ConnectedAccount) -> String?,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val message by produceState<String?>(null, account.id) {
        value =
            removalLoss(account)
                ?: "Removes it from this app only. Your account and ${service.name} stay on your server."
    }
    ConfirmDialog(
        title = "Remove ${account.name}?",
        message = message ?: return,
        confirmLabel = "Remove",
        onConfirm = onRemove,
        onDismiss = onDismiss,
    )
}

/** Each account, or why there are none yet. */
@Composable
private fun ConnectedAccounts(
    state: AccountsState,
    avatars: AccountAvatars,
    onRemove: (String) -> Unit,
    accountRows: @Composable (ConnectedAccount) -> Unit,
) {
    SettingsSection("Connected accounts") {
        val problem = state.storageError
        when {
            problem != null -> {
                ProblemNote(problem)
                ActionButton("Reload accounts", state::reload, Modifier.padding(top = SheetTokens.gap).wideButtonSize())
            }

            state.accounts.isEmpty() -> {
                PageNote(if (state.loading) "Loading accounts…" else "No accounts connected yet.")
            }
        }
        state.accounts.forEach { account ->
            ConnectedAccountRow(account, avatars.accountAvatar(account), onRemove = { onRemove(account.id) })
            accountRows(account)
        }
    }
}

/** The button that connects an account. */
@Composable
private fun AccountsFooter(onConnect: () -> Unit) {
    ActionButton("Connect an account", onConnect, Modifier.wideButtonSize(), primary = true)
}

@Composable
private fun AddAccountSheet(
    state: AccountsState,
    service: AccountService,
    onDismiss: () -> Unit,
) {
    SheetFrame("Connect an account", onDismiss, done = UiAction("Cancel", onClick = onDismiss)) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).sheetFieldInset(),
            verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
        ) { ConnectAccountForm(state, service) }
    }
}
