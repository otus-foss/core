package com.otusfoss.core.avatar.ui.presentation

import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar

/**
 * One avatar for all [emails] of some accounts, as the editor needs it: the avatar it starts from,
 * the photo picker, which addresses a new avatar would replace, each address's avatar now, and how
 * to save.
 */
internal class EveryAvatarEdit(
    val emails: List<String>,
    val shown: ResolvedAvatar?,
    val pickPhoto: (suspend () -> ContactAvatar.Photo?)?,
    val replaced: (ContactAvatar?) -> List<String>,
    val avatarOf: (String) -> ChipAvatar,
    val saveAll: (List<String>, ContactAvatar?) -> Unit,
)

/** The editing of one avatar for every address of [accounts]. */
internal fun OwnAvatarsState.everyEdit(accounts: List<OwnAccount>): EveryAvatarEdit =
    EveryAvatarEdit(
        accounts.flatMap { it.addresses }.distinct(),
        accounts.firstOrNull()?.let(::accountAvatar),
        pickPhoto = if (canPickPhoto) ::pickPhoto else null,
        replaced = { replaced(accounts, it) },
        avatarOf = { email ->
            val account = accounts.first { email in it.addresses }
            avatar(account, email).toChipAvatarOr(account.name, email)
        },
        saveAll = { emails, avatar -> saveAll(accounts, emails, avatar) },
    )
