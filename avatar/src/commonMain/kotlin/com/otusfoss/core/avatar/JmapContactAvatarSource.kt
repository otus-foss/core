package com.otusfoss.core.avatar

import com.otusfoss.core.jmap.GetMethod
import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapConnection
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.JmapType
import com.otusfoss.core.jmap.contacts.AddressBookRights
import com.otusfoss.core.jscontact.Card
import com.otusfoss.core.jscontact.Media
import com.otusfoss.core.jscontact.MediaKind
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlin.io.encoding.Base64
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * Uses standard contacts capabilities, plus the [AVATAR_STYLE_PROPERTY] Otus writes. Never searches
 * another saved login's address books. A Website style counts only in the user's own books: it
 * asks a website, in an app without a website icons switch also unasked, which a shared card must
 * not turn on. With [websiteSwitch], for an app that has the switch, a card's photo shows in place
 * of its Website style while external images are not allowed.
 */
public class JmapContactAvatarSource(
    private val connections: JmapConnections,
    private val images: AvatarImageLoader,
    timeSource: TimeSource = TimeSource.Monotonic,
    private val websiteSwitch: Boolean = false,
) : ContactAvatarSource {
    private val books = ReadableBooks(timeSource)

    override suspend fun avatar(
        request: AvatarRequest,
        allowExternalImages: Boolean,
    ): ContactAvatar? =
        nullUnlessUnreachable {
            // Contacts may live in a separate JMAP account from mail, within the same login.
            val contacts =
                connections.account(request.accountKey, JmapCapability.CONTACTS) ?: return@nullUnlessUnreachable null
            val connection = contacts.connection
            val account = contacts.id
            val readable = books.of(connection, account)
            if (readable.isEmpty()) return@nullUnlessUnreachable null
            val own = readable.filter { it.myRights.mayWrite }.map { it.id }.toSet()
            findContactAvatar(connection, account, request.email, readable.map { it.id }.toSet(), own) { card ->
                val style =
                    card.avatarStyle
                        // The kept books may be a minute old, too old to let a card turn website icons on.
                        ?.takeIf { it.mark != AvatarMark.Website || card.isIn(books.writableNow(connection, account)) }
                val styled = style?.let(ContactAvatar::Styled)
                val photoFirst = websiteSwitch && !allowExternalImages && style?.mark == AvatarMark.Website
                if (styled == null || photoFirst) {
                    loadCard(connection, account, card, allowExternalImages) ?: styled
                } else {
                    styled
                }
            }
        }

    private suspend fun loadCard(
        connection: JmapConnection,
        account: String,
        card: Card,
        external: Boolean,
    ): ContactAvatar.Photo? =
        card.media
            .orEmpty()
            .values
            .filter { it.kind == MediaKind.Photo || it.kind == MediaKind.Logo }
            .sortedWith(
                compareBy({ it.kind != MediaKind.Photo }, { it.pref ?: Int.MAX_VALUE }, { it.blobId ?: it.uri }),
            ).firstNotNullOfOrNull { photo ->
                val image = nullUnlessUnreachable { load(connection, account, photo, external) }
                image?.takeIf { it.isUsable() }?.let {
                    ContactAvatar.Photo(it, photo.mediaType ?: DEFAULT_PHOTO_TYPE)
                }
            }

    private suspend fun load(
        connection: JmapConnection,
        account: String,
        media: Media,
        external: Boolean,
    ): AvatarImage? {
        if (media.blobId != null && media.mediaType in CONTACT_RASTER_TYPES) {
            return connection.contactPhoto(account, media)?.let(::AvatarImage)
        }
        val uri = media.uri
        return when {
            uri.isEmpty() -> null
            uri.startsWith("data:") -> inlineContactImage(uri)
            external -> images.load(uri)
            else -> null
        }
    }
}

/**
 * The image of [media] in [accountId], which the server keeps as a blob (RFC 9610, section 3.5); null
 * for media with no blob or of a type avatars do not decode. Servers such as Stalwart give back a
 * photo sent as a `data:` URI this way.
 */
public suspend fun JmapConnection.contactPhoto(
    accountId: String,
    media: Media,
): ByteArray? {
    val blobId = media.blobId
    val type = media.mediaType?.takeIf { it in CONTACT_RASTER_TYPES }
    if (blobId == null || type == null) return null
    val blob = download(accountId, blobId, type, MAX_AVATAR_BYTES, name = AVATAR_DOWNLOAD_NAME)
    return blob.bytes.takeIf { it.isNotEmpty() && blob.mediaType in CONTACT_RASTER_TYPES }
}

/** Some servers keep data URIs instead of returning a blobId. Bound input before Base64 decoding. */
private fun inlineContactImage(uri: String): AvatarImage? {
    if (uri.length > MAX_INLINE_IMAGE_CHARS) return null
    val header = uri.substringBefore(',')
    val supported =
        header.endsWith(";base64") &&
            header.removePrefix("data:").removeSuffix(";base64") in CONTACT_RASTER_TYPES
    return if (supported) {
        Base64
            .decode(uri.substringAfter(',', ""))
            .takeIf { it.isNotEmpty() && it.size <= MAX_AVATAR_BYTES }
            ?.let(::AvatarImage)
    } else {
        null
    }
}

/**
 * The address books lookups search, read once for the senders of a list instead of once for each.
 * They are kept for [BOOKS_LIFETIME], so a book added or shared since is soon searched too.
 */
private class ReadableBooks(
    private val timeSource: TimeSource,
) {
    private val lock = Mutex()
    private val accounts = mutableMapOf<BooksOwner, KeptBooks>()

    suspend fun of(
        connection: JmapConnection,
        account: String,
    ): List<LookupBook> {
        val owner = BooksOwner(connection, account)
        val kept =
            lock.withLock {
                accounts.values.removeAll { it.expires.hasPassedNow() }
                accounts.getOrPut(owner) { KeptBooks(timeSource.markNow() + BOOKS_LIFETIME) }
            }
        // Lookups that start together wait for one read; a failed one is not kept.
        return kept.lock.withLock { kept.books ?: read(connection, account).also { kept.books = it } }
    }

    /** The books the user may write as the server says now, past what [of] keeps. */
    suspend fun writableNow(
        connection: JmapConnection,
        account: String,
    ): Set<String> = read(connection, account).filter { it.myRights.mayWrite }.map { it.id }.toSet()

    // Servers such as Stalwart may leave the user's own books unsubscribed (RFC 9610, section 2).
    private suspend fun read(
        connection: JmapConnection,
        account: String,
    ): List<LookupBook> =
        connection
            .call(GetMethod(LookupBookType, account, properties = listOf("id", "isSubscribed", "myRights")))
            .list
            .filter { it.myRights.mayRead && (it.isSubscribed || it.myRights.mayWrite) }
}

/** A login that connects again gets a new [connection], so its books are read again. */
private data class BooksOwner(
    val connection: JmapConnection,
    val account: String,
)

private class KeptBooks(
    val expires: TimeMark,
) {
    val lock = Mutex()
    var books: List<LookupBook>? = null
}

/**
 * The parts of an AddressBook that avatar lookup reads. RFC 9610 requires `isSubscribed`, but a
 * server that omits it still shows the book's cards, so a missing value counts as subscribed here.
 */
@Serializable
private data class LookupBook(
    val id: String,
    val isSubscribed: Boolean = true,
    val myRights: AddressBookRights = AddressBookRights(),
)

private val LookupBookType = JmapType("AddressBook", JmapCapability.CONTACTS, LookupBook.serializer())

private val BOOKS_LIFETIME = 1.minutes
private const val MAX_INLINE_IMAGE_CHARS = 700_000
private const val AVATAR_DOWNLOAD_NAME = "avatar"
private const val DEFAULT_PHOTO_TYPE = "image/jpeg"
private val CONTACT_RASTER_TYPES = setOf("image/png", "image/jpeg", "image/webp")
