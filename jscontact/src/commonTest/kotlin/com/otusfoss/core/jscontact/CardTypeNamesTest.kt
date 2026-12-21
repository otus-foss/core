package com.otusfoss.core.jscontact

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class CardTypeNamesTest {
    // Each class writes its own name as its @type, so this pins the names servers see against a rename.
    @Test
    fun aCardOfEveryPropertyWritesTheRfcTypeNames() {
        // The card of all figures names its subject only in full, so a second card adds a name component.
        val named = CardJson.cardWith(""""name": { "components": [{ "kind": "given", "value": "Jo" }] }""")
        val cards = listOf(CardJson.decode(CARD_OF_ALL_FIGURES), named)
        assertEquals(
            setOf(
                "Address",
                "AddressComponent",
                "Anniversary",
                "Author",
                "Calendar",
                "Card",
                "CryptoKey",
                "Directory",
                "EmailAddress",
                "LanguagePref",
                "Link",
                "Media",
                "Name",
                "NameComponent",
                "Nickname",
                "Note",
                "OnlineService",
                "OrgUnit",
                "Organization",
                "PartialDate",
                "PersonalInfo",
                "Phone",
                "Pronouns",
                "Relation",
                "SchedulingAddress",
                "SpeakToAs",
                "Timestamp",
                "Title",
            ),
            cards.flatMap { JsContactJson.encodeToJsonElement(Card.serializer(), it).typeNames() }.toSet(),
        )
    }

    private fun JsonElement.typeNames(): Set<String> =
        when (this) {
            is JsonObject -> values.flatMap { it.typeNames() }.toSet() + setOfNotNull(typeName())
            is JsonArray -> flatMap { it.typeNames() }.toSet()
            else -> emptySet()
        }

    private fun JsonObject.typeName(): String? = (get("@type") as? JsonPrimitive)?.content
}
