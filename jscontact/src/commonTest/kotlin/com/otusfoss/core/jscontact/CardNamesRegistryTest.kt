package com.otusfoss.core.jscontact

import kotlin.test.Test
import kotlin.test.assertEquals

/** The companion constants against the IANA "JSContact Enum Values" registry (RFC 9553, section 3.7). */
class CardNamesRegistryTest {
    @Test
    fun cardKindsMatchTheRegistry() {
        assertRegistered(
            "individual group org",
            listOf(CardKind.Individual, CardKind.Group, CardKind.Org).map { it.value },
        )
    }

    @Test
    fun relationTypesMatchTheRegistry() {
        assertRegistered(
            "colleague friend",
            listOf(RelationType.Colleague, RelationType.Friend).map { it.value },
        )
    }

    @Test
    fun nameComponentKindsMatchTheRegistry() {
        assertRegistered(
            "title given given2 surname surname2 credential generation",
            listOf(
                NameComponentKind.Title,
                NameComponentKind.Given,
                NameComponentKind.Given2,
                NameComponentKind.Surname,
                NameComponentKind.Surname2,
                NameComponentKind.Credential,
                NameComponentKind.Generation,
            ).map { it.value },
        )
    }

    @Test
    fun phoneticSystemsMatchTheRegistry() {
        assertRegistered(
            "ipa",
            listOf(PhoneticSystem.Ipa).map { it.value },
        )
    }

    @Test
    fun grammaticalGendersMatchTheRegistry() {
        assertRegistered(
            "feminine neuter",
            listOf(GrammaticalGender.Feminine, GrammaticalGender.Neuter).map { it.value },
        )
    }

    @Test
    fun titleKindsMatchTheRegistry() {
        assertRegistered("title role", listOf(TitleKind.Title, TitleKind.Role).map { it.value })
    }

    private fun assertRegistered(
        registered: String,
        values: List<String>,
    ) = assertEquals(registered.split(" "), values)
}
