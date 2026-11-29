package com.otusfoss.core.jmap.contacts

import com.otusfoss.core.jmap.JmapSort
import com.otusfoss.core.jmap.QueryMethod
import com.otusfoss.core.jmap.allOf
import com.otusfoss.core.jmap.noneOf
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class ContactCardFilterTest {
    @Test
    fun everyConditionIsSentUnderItsRfcName() {
        // RFC 9610, section 3.3.1, in the order the RFC lists the conditions.
        val filter =
            ContactCardFilter(
                inAddressBook = PERSONAL,
                uid = "22B2C7DF-9120-4969-8460-05956FE6B065",
                email = "joe.bloggs@example.com",
            )
        assertEquals(
            parseObject(
                """{"inAddressBook": "$PERSONAL", "uid": "22B2C7DF-9120-4969-8460-05956FE6B065",
                "email": "joe.bloggs@example.com"}""",
            ),
            filter.toFilter().toJson(),
        )
    }

    @Test
    fun anEmptyConditionMatchesEveryCard() {
        // RFC 9610, section 3.3.1: a condition with no properties always evaluates to true.
        assertEquals(JsonObject(emptyMap()), ContactCardFilter().toFilter().toJson())
    }

    @Test
    fun eachConditionAloneSendsOnlyItsOwnKey() {
        val conditions =
            mapOf(
                "inAddressBook" to ContactCardFilter(inAddressBook = "b1"),
                "uid" to ContactCardFilter(uid = "b1"),
                "email" to ContactCardFilter(email = "b1"),
            )
        conditions.forEach { (key, filter) ->
            assertEquals(parseObject("""{"$key": "b1"}"""), filter.toFilter().toJson(), key)
        }
    }

    @Test
    fun conditionsCombineWithFilterOperators() {
        val filter =
            allOf(
                ContactCardFilter(inAddressBook = PERSONAL).toFilter(),
                noneOf(ContactCardFilter(uid = "u1").toFilter()),
            )
        val query = QueryMethod(ContactCardType, "a0x9", filter, listOf(JmapSort("name/surname")))
        assertEquals(
            parseObject(
                """{"accountId": "a0x9", "filter": {"operator": "AND", "conditions": [
                {"inAddressBook": "$PERSONAL"}, {"operator": "NOT", "conditions": [{"uid": "u1"}]}]},
                "sort": [{"property": "name/surname", "isAscending": true}]}""",
            ),
            query.arguments(),
        )
    }
}
