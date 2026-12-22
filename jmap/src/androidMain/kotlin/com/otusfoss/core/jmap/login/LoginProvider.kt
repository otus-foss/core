package com.otusfoss.core.jmap.login

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle

/**
 * Offers this app's [logins] to [reader], for [AppLoginOffers]. Declare it exported under
 * `${applicationId}.logins`, behind the signature permission `${applicationId}.permission.COPY_LOGINS`,
 * which the reader's manifest asks for. Each call also checks that the caller is the reader's build of
 * the same channel, because the permission would let in any app with the same key.
 */
public abstract class LoginProvider : ContentProvider() {
    protected abstract val reader: OtusApp
    protected abstract val logins: LoginStore

    override fun call(
        method: String,
        arg: String?,
        extras: Bundle?,
    ): Bundle? {
        requireReader()
        return try {
            val answer =
                when (method) {
                    LoginCalls.LOGINS -> LoginCodec.encode(offered())
                    LoginCalls.PASSWORD -> password(arg)
                    else -> null
                }
            answer?.let { Bundle().apply { putString(method, it) } }
        } catch (_: LoginStoreException) {
            null
        }
    }

    private fun requireReader() {
        val context = checkNotNull(context)
        val expected = reader.packageBeside(context.packageName)
        val allowed = callingPackage == expected && context.packageManager.signedAlike(context.packageName, expected)
        if (!allowed) throw SecurityException("Only $expected may read these logins.")
    }

    /** A token belongs to the app it was issued to, so only logins with a password are offered. */
    private fun offered(): List<JmapLogin> = logins.logins().filter { it.method == AuthMethod.Basic }

    private fun password(id: String?): String? =
        offered()
            .firstOrNull { it.id == id }
            ?.let { logins.secret(it.id) as? LoginSecret.Found }
            ?.value

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(
        uri: Uri,
        values: ContentValues?,
    ): Uri? = null

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0
}
