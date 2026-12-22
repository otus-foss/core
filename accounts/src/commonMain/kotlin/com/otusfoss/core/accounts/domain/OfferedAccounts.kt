package com.otusfoss.core.accounts.domain

/** An account the other Otus app is signed in to, which this app may sign in to with a copy of its login. */
public data class OfferedAccount(
    val id: String,
    val sessionUrl: String,
    val username: String,
    val name: String,
)

/** The accounts the other Otus app on this device offers. It offers none when it is missing or not to be trusted. */
public interface OfferedAccounts {
    public suspend fun accounts(): List<OfferedAccount>

    /** What signs in to the account [id], or null when it can't be had. Ask only once the user picked it. */
    public suspend fun draft(id: String): JmapAccountDraft?
}
