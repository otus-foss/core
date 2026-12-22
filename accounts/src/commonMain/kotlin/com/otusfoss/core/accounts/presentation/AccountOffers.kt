package com.otusfoss.core.accounts.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.domain.OfferedAccounts

/**
 * The accounts of the other Otus app that this app can sign in to on one tap. They come from
 * [source], where the platform has one.
 */
public class AccountOffers internal constructor(
    private val source: OfferedAccounts?,
    private val isConnected: (id: String) -> Boolean,
    private val signIn: (read: suspend () -> JmapAccountDraft?) -> Unit,
) {
    private var offered: List<OfferedAccount> by mutableStateOf(emptyList())

    /** The offered accounts that are not connected here yet. Empty until [load]. */
    public val accounts: List<OfferedAccount>
        get() = offered.filterNot { isConnected(it.id) }

    /** Asks the other app, which may start it, so only a page that shows the accounts asks. */
    public suspend fun load() {
        offered = source?.accounts().orEmpty()
    }

    /**
     * Signs in to [account] with a copy of the other app's login, verified like a typed one. When
     * that app can't give the password, nothing happens and the user types it.
     */
    public fun connect(account: OfferedAccount) {
        signIn { source?.draft(account.id) }
    }
}
