package com.otusfoss.core.accounts.data

import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.jmap.oauth.OAuthGrant
import com.otusfoss.core.jmap.oauth.revokeQuietly
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Ends tokens no login uses any more, in [scope]. A server that can't be asked holds nothing up. */
internal class GrantRevocations(
    private val oauth: OAuthClient,
    private val scope: CoroutineScope,
) {
    fun revoke(grant: OAuthGrant) {
        scope.launch { oauth.revokeQuietly(grant) }
    }
}
