package com.otusfoss.core.accounts.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.designsystem.shared.controls.elements.wideButtonSize
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonActionButton
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.shared.rows.components.DockSide

/**
 * Signs in with copies of the logins [appName], the other Otus app, offers: a "Continue as" button for
 * one account, or a card to pick from several, with its bar at [side]. Place it near the
 * [ConnectButton] of the same [draft]. A sign-in that fails fills [draft], so it can be corrected
 * there. Without offers, or while not [shown], it takes no room.
 */
@Composable
public fun OfferedAccountsAction(
    draft: ConnectDraft,
    state: AccountsState,
    appName: String,
    side: DockSide = DockSide.Bottom,
    shown: Boolean = true,
    avatar: @Composable (OfferedAccount) -> ChipAvatar,
) {
    val accounts = state.offers.accounts
    val people = accounts.map { it to NamedAvatar(it.nameAmong(accounts), avatar(it)) }
    // The accent marks one way on, so it moves to Connect once the typed sign-in is ready.
    val primary = !draft.ready
    val enabled = state.status != ConnectStatus.Connecting
    val connect = { picked: List<OfferedAccount> -> state.offers.connect(picked, draft::fill) }
    Collapsible(shown && accounts.isNotEmpty()) {
        if (accounts.size > 1) {
            OfferedAccountsCard(people, appName, primary, enabled, side, draft, connect)
        } else {
            people.forEach { (account, person) ->
                val onClick = { connect(listOf(account)) }
                PersonActionButton("Continue as", person, onClick, Modifier.wideButtonSize(), primary, enabled)
            }
        }
    }
}

/** The account's name, or its username where another of [accounts] has the same name. */
private fun OfferedAccount.nameAmong(accounts: List<OfferedAccount>): String =
    if (accounts.count { it.name == name } > 1) username else name
