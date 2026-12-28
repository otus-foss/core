package com.otusfoss.core.avatar.ui.presentation

/** An account whose [addresses] the user gives avatars, by its [id] and the [name] it shows. */
public data class OwnAccount(
    val id: String,
    val name: String,
    val addresses: List<String>,
)

/** One address of one account. Two accounts may send from the same [email] and show different avatars. */
internal data class OwnAddress(
    val account: OwnAccount,
    val email: String,
)

/** Every address of these accounts, once for each account that has it. */
internal fun List<OwnAccount>.ownAddresses(): List<OwnAddress> =
    flatMap { account -> account.addresses.map { OwnAddress(account, it) } }
        .distinctBy { it.account.id to it.email.lowercase() }
