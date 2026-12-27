package com.otusfoss.core.accounts.presentation

import com.otusfoss.core.accounts.domain.AccountRepository
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.AccountStorageException
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.OfferedAccounts
import com.otusfoss.core.accounts.domain.ProviderSignIns
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation

/** Fixed accounts and fakes for the accounts screenshots. */
internal object DemoAccounts {
    val mail = AccountService("mail", "urn:ietf:params:jmap:mail", "Mailbox")

    val ada =
        ConnectedAccount(
            "ada",
            "Ada Lovelace",
            "ada@example.org",
            "mail.example.org",
            listOf("ada@example.org", "countess@example.org", "*@lovelace.example"),
        )

    val grace = ConnectedAccount("grace", "Grace", "grace@example.net", "jmap.example.net")

    /** Signed in with a plain username, so it has no address of its own. */
    val jdoe = ConnectedAccount("jdoe", "Jdoe", "jdoe", "mail.example.com")

    /** Each account's avatar in blue, and the generated avatar of each address. */
    val avatars =
        object : AccountAvatars {
            override val error: String? = null

            override fun load(accounts: List<ConnectedAccount>) = Unit

            override fun accountAvatar(account: ConnectedAccount) =
                ChipAvatar(account.name.take(1), 0, color = FolderColor.Blue)

            override fun avatar(
                account: ConnectedAccount,
                email: String,
            ) = ChipAvatar(email.take(1).uppercase(), 0)

            override fun kind(
                account: ConnectedAccount,
                email: String,
            ) = "Letters"
        }

    /**
     * Accounts state over a fake server holding [accounts], which answers a sign-in with [outcome],
     * or never when it is null. With [storageFails], the saved accounts can't be read.
     */
    fun state(
        accounts: List<ConnectedAccount> = emptyList(),
        outcome: ConnectOutcome? = null,
        storageFails: Boolean = false,
        loads: Boolean = true,
        signIns: ProviderSignIns? = null,
        offered: OfferedAccounts? = null,
    ) = AccountsState(
        DemoRepository(accounts, outcome, storageFails, loads),
        CoroutineScope(Dispatchers.Unconfined),
        signIns,
        offered,
    )

    /** [state] after a sign-in that ended with [outcome], or is still running for null. */
    fun signedIn(outcome: ConnectOutcome?) =
        state(outcome = outcome).apply {
            connect(JmapAccountDraft("https://mail.example.org/jmap", "ada@example.org", "secret"))
        }

    val wrongPassword = ConnectOutcome.Failed(ConnectFailure.WrongCredentials)
}

private class DemoRepository(
    private val stored: List<ConnectedAccount>,
    private val outcome: ConnectOutcome?,
    private val storageFails: Boolean,
    private val loads: Boolean,
) : AccountRepository {
    override suspend fun accounts(): List<ConnectedAccount> {
        if (!loads) awaitCancellation()
        if (storageFails) throw AccountStorageException(IllegalStateException("locked"))
        return stored
    }

    override suspend fun connect(draft: JmapAccountDraft): ConnectOutcome = outcome ?: awaitCancellation()

    override suspend fun checkServer(sessionUrl: String): ConnectFailure? =
        ConnectFailure.NotJmap.takeIf { "nojmap" in sessionUrl }

    override suspend fun remove(id: String) = Unit
}
