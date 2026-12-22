package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow

/**
 * A row for each account the other Otus app offers, which signs in with a copy of its login on one tap. It
 * fills [draft] too, so a sign-in that fails can be corrected below. Without offers it takes no room.
 */
@Composable
public fun OfferedAccountRows(
    draft: ConnectDraft,
    state: AccountsState,
) {
    Collapsible(state.offers.accounts.isNotEmpty()) {
        Column {
            state.offers.accounts.forEach { account ->
                SettingPageRow("Continue as ${account.username}", onOpen = {
                    if (state.status != ConnectStatus.Connecting) {
                        draft.fill(account)
                        state.offers.connect(account)
                    }
                })
            }
        }
    }
}
