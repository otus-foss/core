package com.otusfoss.core.avatar.ui.presentation

import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar

/**
 * One avatar for all [emails] of some accounts, as the editor needs it: the avatar it starts from,
 * the photo picker, which addresses a new avatar would replace, each address's avatar now, which
 * of them share a card, and how to save.
 */
internal class EveryAvatarEdit(
    val emails: List<String>,
    val shown: ResolvedAvatar?,
    val pickPhoto: (suspend () -> ContactAvatar.Photo?)?,
    val replaced: (ContactAvatar?) -> List<String>,
    val avatarOf: (String) -> ChipAvatar,
    val sharedCards: suspend () -> List<Set<String>>,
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
        sharedCards = { sharedCards(accounts) },
        saveAll = { emails, avatar -> saveAll(accounts, emails, avatar) },
    )

/**
 * For each card that holds several addresses of an account of [accounts], those addresses: saving one
 * of them changes them all.
 */
internal suspend fun OwnAvatarsState.sharedCards(accounts: List<OwnAccount>): List<Set<String>> =
    accounts.flatMap { account ->
        account.addresses
            .map { email -> avatars.cardOf(account.id, email) to email }
            .filter { (card, _) -> card != null }
            .groupBy({ it.first }, { it.second })
            .values
            .map { it.toSet() }
            .filter { it.size > 1 }
    }
