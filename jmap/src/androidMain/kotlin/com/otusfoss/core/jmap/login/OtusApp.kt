package com.otusfoss.core.jmap.login

import android.content.pm.PackageManager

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
): Boolean = checkSignatures(one, other) == PackageManager.SIGNATURE_MATCH

/** What a [LoginProvider] answers, by the names both apps use. Changing one breaks an older partner. */
internal object LoginCalls {
    const val LOGINS = "logins"
    const val PASSWORD = "password"
    const val PICTURE = "picture"
}
