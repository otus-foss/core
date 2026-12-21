package com.otusfoss.core.jmap.contacts

import com.otusfoss.core.jmap.JmapFilter
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * A `ContactCard/query` FilterCondition (RFC 9610, section 3.3.1). Null properties are left out. A
 * card matches only when every given property matches, and a filter with none matches every card.
 *
 * [uid] matches exactly. How [email] matches is up to the server: it should ignore case, treat text
 * in quotes as a phrase, and require every word outside quotes. Inside a phrase, write `\"`, `\'`,
 * and `\\` for a literal quote or backslash. A server that cannot run a filter answers
 * `unsupportedFilter`. The apps send only these conditions; RFC 9610 defines more.
 */
public data class ContactCardFilter(
    /** Matches cards in this AddressBook. */
    val inAddressBook: String? = null,
    /** Matches the card whose JSContact `uid` is exactly this, which may differ from its JMAP id. */
    val uid: String? = null,
    /** Matches the address or label of any email address. */
    val email: String? = null,
) {
    /** The condition as a filter, to send alone or to combine with other filters (RFC 8620, section 5.5). */
    public fun toFilter(): JmapFilter =
        JmapFilter.Condition(
            JsonObject(conditions().mapNotNull { (key, value) -> value?.let { key to JsonPrimitive(it) } }.toMap()),
        )

    private fun conditions(): List<Pair<String, String?>> =
        listOf(
            "inAddressBook" to inAddressBook,
            "uid" to uid,
            "email" to email,
        )
}
