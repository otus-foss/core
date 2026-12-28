package com.otusfoss.core.accounts.data

import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.jmap.oauth.OAuthGrant
import com.otusfoss.core.jmap.oauth.grant
import com.otusfoss.core.jmap.oauth.revokeQuietly
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Ends tokens no login uses any more, in [scope]. A server that can't be asked holds nothing up. */
internal class GrantRevocations(
    private val oauth: OAuthClient,
    private val logins: LoginStore,
    private val scope: CoroutineScope,
) {
    fun revoke(grant: OAuthGrant) {
        scope.launch { if (!isInUse(grant)) oauth.revokeQuietly(grant) }
    }

    /** A server may give one refresh token twice, so ending a replaced grant could end a saved one. */
    private fun isInUse(grant: OAuthGrant): Boolean =
        try {
            logins.logins().any { logins.grant(it.id)?.sharesTokenWith(grant) == true }
        } catch (expected: LoginStoreException) {
            // A token left alive does less harm than a saved account signed out.
            true
        }
}
