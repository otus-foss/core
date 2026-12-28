package com.otusfoss.core.jmap.login

import android.content.pm.PackageManager
import android.content.pm.SigningInfo
import android.os.Build

/** The apps that offer each other their logins. */
public enum class OtusApp { Mail, Calendar }

/** The leading parts every app id has: `com`, `otusfoss`, and the app. The channel's suffix follows them. */
private const val APP_ID_PARTS = 3

/**
 * The app id of this app's build in the channel of [packageName], so `com.otusfoss.calendar.dev`
 * pairs with `com.otusfoss.mail.dev` and never with another channel's build.
 */
internal fun OtusApp.packageBeside(packageName: String): String =
    (listOf("com", "otusfoss", name.lowercase()) + packageName.split('.').drop(APP_ID_PARTS)).joinToString(".")

/** Where the app with [packageName] offers its logins. */
internal fun loginAuthority(packageName: String): String = "$packageName.logins"

/** Whether [one] and [other] are signed with the same key, so the same developer built them. */
internal fun PackageManager.signedAlike(
    one: String,
    other: String,
): Boolean = checkSignatures(one, other) == PackageManager.SIGNATURE_MATCH && holdsSignersOf(other, one)

/**
 * Whether [other] has the certificates [one] is signed with now. [PackageManager.checkSignatures]
 * alone also matches an app signed with a key [one] has since rotated away from, which only Android 9
 * and later can tell apart.
 */
private fun PackageManager.holdsSignersOf(
    other: String,
    one: String,
): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
    val current = signingInfoOf(one)?.apkContentsSigners
    // With more than one signer there is no history.
    val held = signingInfoOf(other)?.run { signingCertificateHistory ?: apkContentsSigners }
    return current != null && held != null && current.all { it in held }
}

private fun PackageManager.signingInfoOf(name: String): SigningInfo? =
    when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
            val flags = PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            getPackageInfo(name, flags).signingInfo
        }

        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
            getPackageInfo(name, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
        }

        else -> {
            null
        }
    }

/** What a [LoginProvider] answers, by the names both apps use. Changing one breaks an older partner. */
internal object LoginCalls {
    const val LOGINS = "logins"
    const val PASSWORD = "password"
    const val PICTURE = "picture"
}
