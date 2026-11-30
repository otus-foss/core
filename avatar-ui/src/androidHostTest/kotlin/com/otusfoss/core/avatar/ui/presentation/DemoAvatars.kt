package com.otusfoss.core.avatar.ui.presentation

import com.otusfoss.core.avatar.AvatarMark
import com.otusfoss.core.avatar.AvatarOrigin
import com.otusfoss.core.avatar.AvatarStyle
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.OwnAvatars
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.generatedAvatar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/** Fixed avatars and fakes for the avatar screenshots. */
internal object DemoAvatars {
    val account =
        OwnAccount("ada", "Ada Lovelace", listOf("ada@example.org", "countess@example.org", "ada@work.example"))

    val lettersStyle = AvatarStyle("Blue", AvatarMark.Letters("AL"))

    val iconStyle = AvatarStyle("Teal", AvatarMark.Icon("work"))

    /** The generated avatar of an address the user never gave one. */
    fun generated(email: String = "ada@example.org") = ResolvedAvatar(generatedAvatar(account.name, email))

    /** An address the user gave [style]. */
    fun styled(
        style: AvatarStyle,
        email: String = "ada@example.org",
    ) = ResolvedAvatar(generatedAvatar(account.name, email), origin = AvatarOrigin.Contact, style = style)

    /**
     * The user's avatars, loaded: the sign-in address has letters, the second address an icon, and
     * the third the generated avatar. With [photos], the sheet offers Your photo.
     */
    fun state(photos: Boolean = true) =
        OwnAvatarsState(
            DemoOwnAvatars(mapOf("ada@example.org" to lettersStyle, "countess@example.org" to iconStyle)),
            photos = if (photos) ({ null }) else null,
            CoroutineScope(Dispatchers.Unconfined),
        ).apply { load(listOf(account)) }
}

private class DemoOwnAvatars(
    private val styles: Map<String, AvatarStyle>,
) : OwnAvatars {
    override suspend fun avatar(
        accountKey: String,
        email: String,
        name: String,
    ): ResolvedAvatar =
        styles[email]?.let { DemoAvatars.styled(it, email) } ?: ResolvedAvatar(generatedAvatar(name, email))

    override suspend fun save(
        accountKey: String,
        email: String,
        name: String,
        avatar: ContactAvatar?,
    ) = Unit
}
