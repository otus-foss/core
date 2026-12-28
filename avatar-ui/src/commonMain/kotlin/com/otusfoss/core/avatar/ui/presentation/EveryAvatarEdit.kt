package com.otusfoss.core.avatar.ui.presentation

import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar

/**
 * One avatar for all [addresses] of some accounts, as the editor needs it: the avatar it starts
 * from, the photo picker, which addresses a new avatar would replace, each address's avatar now,
 * which of some addresses share a card, and how to save.
 */
internal class EveryAvatarEdit(
    val addresses: List<OwnAddress>,
    val shown: ResolvedAvatar?,
    val pickPhoto: (suspend () -> ContactAvatar.Photo?)?,
    val replaced: (ContactAvatar?) -> List<OwnAddress>,
    val avatarOf: (OwnAddress) -> ChipAvatar,
    val sharedCards: suspend (List<OwnAddress>) -> List<Set<OwnAddress>>,
    val saveAll: (List<OwnAddress>, ContactAvatar?) -> Unit,
)

/** The editing of one avatar for every address of [accounts]. */
internal fun OwnAvatarsState.everyEdit(accounts: List<OwnAccount>): EveryAvatarEdit =
    EveryAvatarEdit(
        accounts.ownAddresses(),
        accounts.firstOrNull()?.let(::accountAvatar),
        pickPhoto = if (canPickPhoto) ::pickPhoto else null,
        replaced = { replaced(accounts, it) },
        avatarOf = { (account, email) -> avatar(account, email).toChipAvatarOr(account.name, email) },
        sharedCards = ::sharedCards,
        saveAll = { addresses, avatar -> addresses.forEach { save(it.account, it.email, avatar) } },
    )

/**
 * For each card that holds several of [addresses] in one account, those addresses: saving one of them
 * changes them all.
 */
internal suspend fun OwnAvatarsState.sharedCards(addresses: List<OwnAddress>): List<Set<OwnAddress>> =
    addresses
        .map { address -> avatars.cardOf(address.account.id, address.email) to address }
        .filter { (card, _) -> card != null }
        .groupBy({ (card, address) -> address.account.id to card }, { it.second })
        .values
        .map { it.toSet() }
        .filter { it.size > 1 }
