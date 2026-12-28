package com.otusfoss.core.jmap.login

import android.os.Bundle
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

/** Long enough to ask a server for a picture that is not on the device. */
private val PICTURE_TIMEOUT = 10.seconds

/**
 * Offers this app's [logins] to [reader], for [AppLoginOffers]. Declare it exported under
 * `${applicationId}.logins`, behind the signature permission `${applicationId}.permission.COPY_LOGINS`,
 * which the reader's manifest asks for. Each call also checks that the caller is the reader's build of
 * the same channel, because the permission would let in any app with the same key.
 */
public abstract class LoginProvider : CallProvider() {
    protected abstract val reader: OtusApp
    protected abstract val logins: LoginStore

    /** The picture this app shows for [login], in the avatar module's format, or null when it has none. */
    protected abstract suspend fun picture(login: JmapLogin): ByteArray?

    override fun call(
        method: String,
        arg: String?,
        extras: Bundle?,
    ): Bundle? {
        requireReader()
        return try {
            answer(method, arg)
        } catch (_: LoginStoreException) {
            null
        }
    }

    private fun answer(
        method: String,
        id: String?,
    ): Bundle? =
        when (method) {
            LoginCalls.LOGINS -> Bundle().apply { putString(method, LoginCodec.encode(offered())) }
            LoginCalls.PASSWORD -> password(id)?.let { Bundle().apply { putString(method, it) } }
            LoginCalls.PICTURE -> picture(id)?.let { Bundle().apply { putByteArray(method, it) } }
            else -> null
        }

    private fun requireReader() {
        val context = checkNotNull(context)
        val expected = reader.packageBeside(context.packageName)
        val allowed = callingPackage == expected && context.packageManager.signedAlike(context.packageName, expected)
        if (!allowed) throw SecurityException("Only $expected may read these logins.")
    }

    /** A token belongs to the app it was issued to, so only logins with a password are offered. */
    private fun offered(): List<JmapLogin> = logins.logins().filter { it.method == AuthMethod.Basic }

    private fun login(id: String?): JmapLogin? = offered().firstOrNull { it.id == id }

    /** Calls come on a thread of their own. A picture that takes too long is left out. */
    private fun picture(id: String?): ByteArray? {
        val login = login(id) ?: return null
        return runBlocking { withTimeoutOrNull(PICTURE_TIMEOUT) { picture(login) } }
    }

    /** A browser sign-in may be saved between the two reads, so the kind is checked again after. */
    private fun password(id: String?): String? {
        val secret = login(id)?.let { logins.secret(it.id) as? LoginSecret.Found }
        return secret?.value?.takeIf { login(id) != null }
    }
}
