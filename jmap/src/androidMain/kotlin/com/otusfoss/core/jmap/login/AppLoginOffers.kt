package com.otusfoss.core.jmap.login

import android.content.Context
import android.os.Bundle
import android.os.RemoteException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

/**
 * The logins of [app]'s build in this app's channel, which its [LoginProvider] hands over. The
 * manifest must name that build under `queries` and ask for its permission. An app under that name
 * with another key is not asked.
 */
public class AppLoginOffers(
    context: Context,
    app: OtusApp,
    private val io: CoroutineContext = Dispatchers.IO,
) : LoginOffers {
    private val context = context.applicationContext
    private val partner = app.packageBeside(context.packageName)
    private val authority = loginAuthority(partner)

    override suspend fun logins(): List<JmapLogin> =
        when (val decoded = LoginCodec.decode(ask(LoginCalls.LOGINS)?.getString(LoginCalls.LOGINS))) {
            is LoginCodec.Decoded.Logins -> decoded.logins
            is LoginCodec.Decoded.Unreadable -> emptyList()
        }

    override suspend fun password(id: String): String? = ask(LoginCalls.PASSWORD, id)?.getString(LoginCalls.PASSWORD)

    override suspend fun picture(id: String): ByteArray? = ask(LoginCalls.PICTURE, id)?.getByteArray(LoginCalls.PICTURE)

    private suspend fun ask(
        method: String,
        id: String? = null,
    ): Bundle? =
        withContext(io) {
            try {
                if (isPartnerInstalled()) call(method, id) else null
            } catch (_: RemoteException) {
                null
            } catch (_: SecurityException) {
                null
            }
        }

    private fun isPartnerInstalled(): Boolean {
        val packages = context.packageManager
        val owner = packages.resolveContentProvider(authority, 0)?.packageName
        return owner == partner && packages.signedAlike(context.packageName, partner)
    }

    /** Unstable, so a partner that dies while it answers does not take this app with it. */
    private fun call(
        method: String,
        id: String?,
    ): Bundle? =
        context.contentResolver
            .acquireUnstableContentProviderClient(authority)
            ?.use { it.call(method, id, null) }
}
