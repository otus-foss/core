package com.otusfoss.core.accounts.presentation.components

import androidx.compose.runtime.Composable
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.rows.elements.RowButton
import com.otusfoss.core.designsystem.shared.settings.components.SettingRow
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens

/** One connected account: its [avatar], its name over its sign-in and server, and a button that removes it. */
@Composable
public fun ConnectedAccountRow(
    account: ConnectedAccount,
    avatar: ChipAvatar,
    onRemove: () -> Unit,
) {
    SettingRow(
        account.name,
        onClick = null,
        leading = { PersonAvatar(avatar, EntryTokens.avatarSize) },
        description = connectedAccountDetail(account),
        names = true,
    ) { RowButton("Remove", onRemove, accessibilityLabel = "Remove ${account.name}") }
}

/**
 * The sign-in when it is not the account's name, the wildcard addresses, which have no avatar to
 * list them by, and the server.
 */
internal fun connectedAccountDetail(account: ConnectedAccount): String =
    (listOf(account.username) + account.emailAddresses.filter { '*' in it })
        .filterNot { it.equals(account.name, ignoreCase = true) }
        .distinctBy { it.lowercase() }
        .plus(account.server)
        .joinToString("\n")
