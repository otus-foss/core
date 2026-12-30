package com.otusfoss.core.jmap

import com.otusfoss.core.jmap.oauth.OAuthGrant
import com.otusfoss.core.jmap.oauth.OAuthRenewals
import kotlinx.coroutines.flow.MutableStateFlow

/** Where a [JmapConnection] gets the credentials of its next request. */
internal interface JmapCredentials {
    suspend fun current(): JmapAuth

    /** Other credentials to try after a 401 for [rejected], or null when there are none. */
    suspend fun renewed(rejected: JmapAuth): JmapAuth?
}

/**
 * Runs [block] once more with renewed credentials after a 401. The server did nothing for the
 * refused request, so even one that changes something is safe to send again.
 */
internal suspend fun <T> JmapCredentials.authorized(block: suspend (JmapAuth) -> T): T {
    val auth = current()
    return try {
        block(auth)
    } catch (error: JmapException.Unauthorized) {
        block(renewed(auth) ?: throw error)
    }
}

/** A password or a token that stays the same until the user signs in again. */
internal class FixedCredentials(
    private val auth: JmapAuth,
) : JmapCredentials {
    override suspend fun current(): JmapAuth = auth

    override suspend fun renewed(rejected: JmapAuth): JmapAuth? = null
}

/** The tokens of the login [loginId], read from storage once and again whenever they need renewing. */
internal class RenewedCredentials(
    private val loginId: String,
    private val renewals: OAuthRenewals,
    private val isEnding: (OAuthGrant) -> Boolean,
) : JmapCredentials {
    private val held = MutableStateFlow<OAuthGrant?>(null)

    override suspend fun current(): JmapAuth = (held.value?.takeUnless(isEnding) ?: read(rejected = null)).auth()

    override suspend fun renewed(rejected: JmapAuth): JmapAuth = read(rejected).auth()

    private suspend fun read(rejected: JmapAuth?): OAuthGrant =
        renewals.current(loginId, rejected).also { held.value = it }
}
