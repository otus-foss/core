package com.otusfoss.core.accounts.presentation

import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.presentation.components.connectedAccountDetail
import kotlin.test.Test
import kotlin.test.assertEquals

class ConnectedAccountDetailTest {
    @Test
    fun theSignInStandsAboveTheServer() {
        val account = ConnectedAccount("ada", "Ada Lovelace", "ada@example.org", "mail.example.org")
        assertEquals("ada@example.org\nmail.example.org", connectedAccountDetail(account))
    }

    @Test
    fun aUsernameThatIsNoAddressIsShownToo() {
        val account = ConnectedAccount("ada", "Ada Lovelace", "ada", "mail.example.org")
        assertEquals("ada\nmail.example.org", connectedAccountDetail(account))
    }

    @Test
    fun anAccountNamedByItsUsernameShowsOnlyTheServer() {
        val account = ConnectedAccount("otus", "otus", "Otus", "mail.example.org")
        assertEquals("mail.example.org", connectedAccountDetail(account))
    }

    @Test
    fun ofTheOtherAddressesOnlyWildcardsAreShown() {
        val account =
            ConnectedAccount(
                "ada",
                "Ada",
                "ada@example.org",
                "mail.example.org",
                emailAddresses = listOf("Ada@example.org", "work@other.example", "work@other.example", "*@example.org"),
            )
        assertEquals("ada@example.org\n*@example.org\nmail.example.org", connectedAccountDetail(account))
    }

    @Test
    fun anAccountNamedByItsAddressShowsOnlyTheServer() {
        val account =
            ConnectedAccount(
                "ada",
                "ada@example.org",
                "Ada@example.org",
                "mail.example.org",
                emailAddresses = listOf("ada@example.org", "ada@other.example"),
            )
        assertEquals("mail.example.org", connectedAccountDetail(account))
    }
}
