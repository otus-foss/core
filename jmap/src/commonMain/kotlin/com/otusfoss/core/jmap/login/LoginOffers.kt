package com.otusfoss.core.jmap.login

/**
 * The logins another Otus app on this device offers to copy, so its user types nothing twice. The
 * copy is made once: afterwards each app keeps and removes its own login. A partner that is missing,
 * locked, or not to be trusted offers nothing.
 */
public interface LoginOffers {
    public suspend fun logins(): List<JmapLogin>

    /** The password of the login [id], or null when the partner can't give it. Ask only once the user picked it. */
    public suspend fun password(id: String): String?

    /** The picture the partner shows for the login [id], in the avatar module's format, or null when it has none. */
    public suspend fun picture(id: String): ByteArray?
}
