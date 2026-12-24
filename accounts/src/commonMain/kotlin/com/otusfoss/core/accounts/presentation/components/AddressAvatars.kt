package com.otusfoss.core.accounts.presentation.components

import androidx.compose.runtime.Composable
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.domain.ownAddresses
import com.otusfoss.core.accounts.presentation.AccountAvatars
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.shared.pages.elements.ProblemNote
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingsSection
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens

/**
 * The avatar of every address of [accounts], each a row that changes it with [onEdit], which gets
 * the account and the address. With several addresses, the first row changes them all with
 * [onEditEvery], and its [note] says where the app shows them. Without addresses, such as accounts
 * signed in with a plain username while their server is unreachable, there is nothing to show.
 */
@Composable
internal fun AddressAvatars(
    accounts: List<ConnectedAccount>,
    avatars: AccountAvatars,
    note: String?,
    onEdit: (account: String, email: String) -> Unit,
    onEditEvery: () -> Unit,
) {
    val addresses = accounts.flatMap { account -> account.ownAddresses.map { account to it } }
    if (addresses.isEmpty()) return
    SettingsSection("Address avatars") {
        if (addresses.size > 1) {
            SettingPageRow(
                "Change the avatar of every address",
                onEditEvery,
                description = note,
                icon = Res.drawable.symbol_person,
            )
        }
        addresses.forEach { (account, email) ->
            PersonRow(email, avatars.kind(account, email), { onEdit(account.id, email) }) {
                PersonAvatar(avatars.avatar(account, email), EntryTokens.avatarSize)
            }
        }
        avatars.error?.let { ProblemNote(it) }
    }
}
