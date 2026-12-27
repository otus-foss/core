package com.otusfoss.core.avatar.ui.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.avatar.AvatarOrigin
import com.otusfoss.core.avatar.AvatarPhotoPicker
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.GeneratedAvatar
import com.otusfoss.core.avatar.OwnAvatarException
import com.otusfoss.core.avatar.OwnAvatarFailure
import com.otusfoss.core.avatar.OwnAvatars
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.generatedAvatar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The avatar of each of the user's own addresses. A save shows the new avatar at once and puts the
 * last saved one back if the server refuses it. Saves run one at a time, so a quick second save
 * finds the self card the first one made instead of making another. [onChange] runs after a save,
 * so the app can redraw the avatars it already shows. Without [photos], the sheet offers no Photo
 * choice.
 */
public class OwnAvatarsState(
    internal val avatars: OwnAvatars,
    private val photos: AvatarPhotoPicker?,
    private val scope: CoroutineScope,
    private val onChange: () -> Unit = {},
) {
    private var shown: Map<AddressKey, ResolvedAvatar> by mutableStateOf(emptyMap())

    /** What the server holds, as last loaded or saved, to roll a failed save back to. */
    private var saved: Map<AddressKey, ResolvedAvatar> = emptyMap()

    /** The newest save of each address while it runs; older saves and lookups leave the screen alone. */
    private var newest: Map<AddressKey, Any> = emptyMap()

    /** How often a save of each address succeeded, so a lookup started before one cannot undo it. */
    private var writes: Map<AddressKey, Int> = emptyMap()

    private val saving = Mutex()

    public var error: String? by mutableStateOf(null)
        private set

    public val canPickPhoto: Boolean get() = photos != null

    /** What [email] of [account] shows now, or null before it loads. */
    public fun avatar(
        account: OwnAccount,
        email: String,
    ): ResolvedAvatar? = shown[key(account, email)]

    /**
     * The avatar [account] shows as a whole: its first address's, which is the sign-in address
     * when that is one, as the sidebar shows it. Null before it loads.
     */
    public fun accountAvatar(account: OwnAccount): ResolvedAvatar? =
        account.addresses.firstOrNull()?.let { shown[key(account, it)] }

    /** Loads the avatar of every address of [accounts]. */
    public fun load(accounts: List<OwnAccount>) {
        accounts.forEach { account ->
            account.addresses.forEach { email ->
                val key = key(account, email)
                scope.launch {
                    val before = writes[key]
                    val found = avatars.avatar(account.id, email, account.name)
                    if (writes[key] == before) confirm(key, found)
                }
            }
        }
    }

    public suspend fun pickPhoto(): ContactAvatar.Photo? = photos?.pick()

    /**
     * The addresses of [accounts] whose own avatar would change if [avatar] went to all of them:
     * those with a photo or a style of their own that differs from it, and those not looked up yet,
     * which may have one.
     */
    internal fun replaced(
        accounts: List<OwnAccount>,
        avatar: ContactAvatar?,
    ): List<OwnAddress> =
        accounts.ownAddresses().filter { (account, email) ->
            val now = shown[key(account, email)] ?: return@filter true
            now.isSet && !now.looksLike(avatar.resolved(now.fallback))
        }

    /** Saves [avatar] for [email], or goes back to the generated avatar when it is null. */
    public fun save(
        account: OwnAccount,
        email: String,
        avatar: ContactAvatar?,
    ) {
        val key = key(account, email)
        val fallback = shown[key]?.fallback ?: generatedAvatar(account.name, email)
        val save = Any()
        newest = newest + (key to save)
        error = null
        show(key, avatar.resolved(fallback))
        scope.launch {
            saving.withLock {
                try {
                    avatars.save(account.id, email, account.name, avatar)
                    writes = writes + (key to (writes[key] ?: 0) + 1)
                    onChange()
                    val stored = avatars.avatar(account.id, email, account.name)
                    retire(key, save)
                    confirm(key, stored)
                } catch (failure: OwnAvatarException) {
                    // Back to what the server holds, or to nothing while that is not known yet.
                    if (retire(key, save)) shown = saved[key]?.let { shown + (key to it) } ?: (shown - key)
                    error = failure.reason.message()
                }
            }
        }
    }

    /** Ends [save] and says whether no newer save of the address is waiting. */
    private fun retire(
        key: AddressKey,
        save: Any,
    ): Boolean {
        if (newest[key] !== save) return false
        newest = newest - key
        return true
    }

    /** Records what the server holds, and shows it unless a save is running. */
    private fun confirm(
        key: AddressKey,
        avatar: ResolvedAvatar,
    ) {
        saved = saved + (key to avatar)
        // Same-looking bytes from the server would decode again and flash the initials.
        if (key !in newest && !avatar.looksLike(shown[key])) show(key, avatar)
    }

    private fun show(
        key: AddressKey,
        avatar: ResolvedAvatar,
    ) {
        shown = shown + (key to avatar)
    }

    private fun key(
        account: OwnAccount,
        email: String,
    ) = AddressKey(account.id, email.lowercase())

    private data class AddressKey(
        val account: String,
        val email: String,
    )
}

private fun ContactAvatar?.resolved(fallback: GeneratedAvatar): ResolvedAvatar =
    when (this) {
        is ContactAvatar.Photo -> ResolvedAvatar(fallback, image, AvatarOrigin.Contact)
        is ContactAvatar.Styled -> ResolvedAvatar(fallback, origin = AvatarOrigin.Contact, style = style)
        null -> ResolvedAvatar(fallback)
    }

/** Whether the user gave this address an avatar: a photo or a style rather than the generated one. */
internal val ResolvedAvatar.isSet: Boolean get() = style != null || origin == AvatarOrigin.Contact

private fun ResolvedAvatar.looksLike(other: ResolvedAvatar?): Boolean =
    other != null && style == other.style && origin == other.origin && image?.bytes.contentEquals(other.image?.bytes)

private fun OwnAvatarFailure.message(): String =
    when (this) {
        OwnAvatarFailure.NoContacts -> "Your server doesn't offer contacts, so it can't keep an avatar."
        OwnAvatarFailure.ReadOnly -> "Couldn't save the avatar: your address book is read-only."
        OwnAvatarFailure.Failed -> "Couldn't save the avatar. Try again."
    }

/** What kind of avatar [email] of [account] shows, such as "Letters" or "Photo". */
public fun OwnAvatarsState.kind(
    account: OwnAccount,
    email: String,
): String = AvatarKind.of(avatar(account, email)).label
