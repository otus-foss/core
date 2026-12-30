package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.domain.OfferedAccounts
import com.otusfoss.core.jmap.login.LoginOffers

/** The accounts behind the other app's [offers]. */
public class LoginOfferedAccounts(
    private val offers: LoginOffers,
) : OfferedAccounts {
    override suspend fun accounts(): List<OfferedAccount> =
        offers.logins().map { OfferedAccount(it.id, it.sessionUrl, it.username, it.name) }

    override suspend fun draft(id: String): JmapAccountDraft? =
        offers.logins().firstOrNull { it.id == id }?.let { login ->
            offers.password(id)?.let { JmapAccountDraft(login.sessionUrl, login.username, it, login.trustedOrigins) }
        }

    override suspend fun picture(id: String): ByteArray? = offers.picture(id)
}
