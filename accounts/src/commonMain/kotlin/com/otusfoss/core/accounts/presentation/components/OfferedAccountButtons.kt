package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonActionButton
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/**
 * A "Continue as" button for each account the other Otus app offers, which signs in with a copy of its
 * login on one tap. Place them above the [ConnectButton] of the same [draft]. A tap fills [draft] too, so
 * a sign-in that fails can be corrected there. Without offers they take no room.
 */
@Composable
public fun OfferedAccountButtons(
    draft: ConnectDraft,
    state: AccountsState,
    avatar: (OfferedAccount) -> ChipAvatar,
) {
    val accounts = state.offers.accounts
    Collapsible(accounts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap)) {
            accounts.forEach { account ->
                PersonActionButton(
                    "Continue as",
                    NamedAvatar(account.nameAmong(accounts), avatar(account)),
                    {
                        draft.fill(account)
                        state.offers.connect(account)
                    },
                    Modifier.fillMaxWidth(),
                    // The accent marks one way on: a single offer, until the typed sign-in is ready.
                    primary = accounts.size == 1 && !draft.ready,
                    enabled = state.status != ConnectStatus.Connecting,
                )
            }
        }
    }
}

/** The account's name, or its username where another of [accounts] has the same name. */
private fun OfferedAccount.nameAmong(accounts: List<OfferedAccount>): String =
    if (accounts.count { it.name == name } > 1) username else name
