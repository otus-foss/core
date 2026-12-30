package com.otusfoss.core.accounts.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.domain.OfferedAccounts

/**
 * The accounts of the other Otus app that this app can sign in to on one tap. They come from
 * [source], where the platform has one.
 */
public class AccountOffers internal constructor(
    private val source: OfferedAccounts?,
    private val attempts: ConnectAttempts,
    private val isConnected: (id: String) -> Boolean,
) {
    private var offered: List<OfferedAccount> by mutableStateOf(emptyList())
    private var pictures: Map<String, ByteArray> by mutableStateOf(emptyMap())

    /** The offered accounts that are not connected here yet. Empty until [load]. */
    public val accounts: List<OfferedAccount>
        get() = offered.filterNot { isConnected(it.id) }

    /** The picture the other app shows for [account], or null before it arrives or when there is none. */
    public fun picture(account: OfferedAccount): ByteArray? = pictures[account.id]

    /**
     * Asks the other app, which may start it, so only a page that shows the accounts asks. The accounts
     * show before their pictures, which come one at a time to stay within what Android passes between apps.
     */
    public suspend fun load() {
        offered = source?.accounts().orEmpty()
        accounts.forEach { account ->
            source?.picture(account.id)?.let { pictures = pictures + (account.id to it) }
        }
    }

    /**
     * Signs in to [picked] one after another with copies of the other app's logins, verified like typed
     * ones. An account that fails does not keep the rest from connecting. The first that fails goes to
     * [onUnfinished] and decides the status. It is [ConnectStatus.Idle] when the other app can't give the
     * password, so the user types it.
     */
    public fun connect(
        picked: List<OfferedAccount>,
        onUnfinished: (OfferedAccount) -> Unit = {},
    ) {
        attempts.start {
            val results = picked.map { it to signInTo(it) }
            val (account, status) = results.firstOrNull { it.second !is ConnectStatus.Connected } ?: results.last()
            if (status !is ConnectStatus.Connected) onUnfinished(account)
            status
        }
    }

    private suspend fun signInTo(account: OfferedAccount): ConnectStatus =
        source?.draft(account.id)?.let { attempts.attempt(it) } ?: ConnectStatus.Idle
}
