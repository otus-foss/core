package com.otusfoss.core.accounts.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.accounts.domain.AccountRepository
import com.otusfoss.core.accounts.domain.AccountStorageException
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.OfferedAccounts
import com.otusfoss.core.accounts.domain.ProviderSignIns
import com.otusfoss.core.accounts.domain.SignInProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

public sealed interface ConnectStatus {
    public data object Idle : ConnectStatus

    /** A provider's page is open in the browser; the password fields still work. */
    public data object WaitingForBrowser : ConnectStatus

    public data object Connecting : ConnectStatus

    public data class Connected(
        val name: String,
    ) : ConnectStatus

    public data class Failed(
        val reason: ConnectFailure,
    ) : ConnectStatus

    /** Sign-in would go to [host]; the user decides whether to trust it. */
    public data class ConfirmHost(
        val host: String,
    ) : ConnectStatus
}

/**
 * Screen state for connected accounts. [onChange] runs after an account is added or removed. Without
 * [signIns], accounts connect with a server and a password only. [offered] are the accounts of the
 * other Otus app, where the platform has them.
 */
public class AccountsState(
    private val repository: AccountRepository,
    private val scope: CoroutineScope,
    private val signIns: ProviderSignIns? = null,
    offered: OfferedAccounts? = null,
    private val onChange: () -> Unit = {},
) {
    public var accounts: List<ConnectedAccount> by mutableStateOf(emptyList())
        private set
    public val status: ConnectStatus get() = attempts.status

    /** The provider the last sign-in went through, or null when it used a password. */
    public val provider: SignInProvider? get() = attempts.provider
    public val providers: List<SignInProvider> get() = signIns?.providers.orEmpty()

    public var storageError: String? by mutableStateOf(null)
        private set
    public var loading: Boolean by mutableStateOf(true)
        private set

    private var loadingAccounts: Job? = null
    private var loadGeneration = 0
    private val attempts =
        ConnectAttempts(repository, scope, signIns) {
            onChange()
            reload()
        }

    /** What the other app offers to sign in to. */
    public val offers: AccountOffers = AccountOffers(offered, attempts) { id -> accounts.any { it.id == id } }

    init {
        reload()
    }

    public fun connect(draft: JmapAccountDraft): Unit = attempts.connect(draft)

    /** Opens the page of [provider] in the browser; what comes back from it goes on by itself. */
    public fun signIn(provider: SignInProvider): Unit = attempts.signIn(provider)

    /** Retries the pending sign-in, trusting only the host the user just approved. */
    public fun trustHost(): Unit = attempts.trustHost()

    /** Drops pending credentials and cancels a connection when its sheet closes. */
    public fun cancelConnect(): Unit = attempts.cancel()

    /** Why [sessionUrl] can't be a JMAP server, or null when it can. */
    public suspend fun checkServer(sessionUrl: String): ConnectFailure? = repository.checkServer(sessionUrl)

    /** The server at [sessionUrl] as a provider, or null when it offers no sign-in in the browser. */
    public suspend fun providerAt(sessionUrl: String): SignInProvider? = signIns?.offeredBy(sessionUrl)

    public fun reload() {
        loadingAccounts?.cancel()
        val generation = ++loadGeneration
        loadingAccounts =
            scope.launch {
                loading = true
                try {
                    // The saved accounts end [loading], since a slow server must not hold back the app.
                    // An account already shown keeps the addresses its server told.
                    val saved = repository.savedOrNone()
                    if (saved.isNotEmpty()) {
                        accounts = saved.map { account -> accounts.firstOrNull { it.id == account.id } ?: account }
                        loading = false
                    }
                    readAccounts()
                } finally {
                    // A cancelled load finishes after its replacement started; only the latest load ends loading.
                    if (generation == loadGeneration) loading = false
                }
                retryMissingAddresses()
            }
    }

    /**
     * Asks again while a server could not tell an account's addresses, such as when the app starts
     * offline. Without them, the account's own address shows up in Reply all and among the people.
     */
    private suspend fun retryMissingAddresses() {
        for (wait in ADDRESS_RETRY_DELAYS) {
            if (accounts.none { it.addressesMissing }) return
            delay(wait)
            readAccounts()
        }
    }

    private suspend fun readAccounts() {
        try {
            accounts = repository.accounts()
            storageError = null
        } catch (expected: AccountStorageException) {
            storageError = "Couldn't load saved accounts. Try again."
        }
    }

    public fun remove(id: String) {
        scope.launch {
            try {
                repository.remove(id)
                onChange()
                reload()
            } catch (expected: AccountStorageException) {
                storageError = "Couldn't remove the account. Try removing it again."
            }
        }
    }
}

/** Waits between asks for addresses a server could not tell, longer each time. */
private val ADDRESS_RETRY_DELAYS = listOf(5.seconds, 30.seconds, 2.minutes, 10.minutes)

/** The saved accounts, or none while they cannot be read, which reading the accounts reports. */
private suspend fun AccountRepository.savedOrNone(): List<ConnectedAccount> =
    try {
        savedAccounts()
    } catch (expected: AccountStorageException) {
        emptyList()
    }
