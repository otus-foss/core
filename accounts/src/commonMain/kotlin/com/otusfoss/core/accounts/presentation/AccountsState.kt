package com.otusfoss.core.accounts.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.accounts.domain.AccountRepository
import com.otusfoss.core.accounts.domain.AccountStorageException
import com.otusfoss.core.accounts.domain.BrowserReturn
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.ConnectedAccount
import com.otusfoss.core.accounts.domain.FinishedSignIn
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.ProviderSignIns
import com.otusfoss.core.accounts.domain.SignInProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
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
 * [signIns], accounts connect with a server and a password only.
 */
public class AccountsState(
    private val repository: AccountRepository,
    private val scope: CoroutineScope,
    private val signIns: ProviderSignIns? = null,
    private val onChange: () -> Unit = {},
) {
    public var accounts: List<ConnectedAccount> by mutableStateOf(emptyList())
        private set
    public var status: ConnectStatus by mutableStateOf(ConnectStatus.Idle)
        private set

    /** The provider the last sign-in went through, or null when it used a password. */
    public var provider: SignInProvider? by mutableStateOf(null)
        private set
    public val providers: List<SignInProvider> get() = signIns?.providers.orEmpty()

    public var storageError: String? by mutableStateOf(null)
        private set
    public var loading: Boolean by mutableStateOf(true)
        private set

    /** Held in memory only while the user decides about another host. */
    private var pending: PendingTrust? = null
    private var connecting: Job? = null
    private var loadingAccounts: Job? = null
    private var loadGeneration = 0

    init {
        reload()
        signIns?.let { scope.launch { it.returns.collect(::onReturn) } }
    }

    public fun connect(draft: JmapAccountDraft) {
        if (status == ConnectStatus.Connecting) return
        connecting?.cancel()
        provider = null
        signIns?.let { scope.launch { it.cancel() } }
        attempt { show(repository.connect(draft)) { origin -> PendingTrust.Password(draft, origin) } }
    }

    /** Opens the page of [provider] in the browser; what comes back from it goes on by itself. */
    public fun signIn(provider: SignInProvider) {
        val signIns = signIns ?: return
        if (status == ConnectStatus.Connecting || status == ConnectStatus.WaitingForBrowser) return
        this.provider = provider
        pending = null
        status = ConnectStatus.WaitingForBrowser
        connecting = scope.launch { signIns.start(provider)?.let { status = ConnectStatus.Failed(it) } }
    }

    private fun onReturn(result: BrowserReturn) {
        when (result) {
            is BrowserReturn.Redirected -> {
                finishSignIn { finish(result.uri) }
            }

            BrowserReturn.Resumed -> {
                if (status == ConnectStatus.WaitingForBrowser) {
                    status = ConnectStatus.Failed(ConnectFailure.SignInUnfinished)
                }
            }
        }
    }

    /** A return that no sign-in waits for changes nothing on screen. */
    private fun finishSignIn(finish: suspend ProviderSignIns.() -> FinishedSignIn?) {
        val signIns = signIns ?: return
        if (status == ConnectStatus.Connecting) return
        val before = status
        attempt {
            val finished = signIns.finish()
            if (finished == null) {
                status = before
            } else {
                provider = finished.provider
                show(finished.outcome, PendingTrust::Provider)
            }
        }
    }

    private fun attempt(connect: suspend CoroutineScope.() -> Unit) {
        status = ConnectStatus.Connecting
        pending = null
        connecting = scope.launch(block = connect)
    }

    private fun CoroutineScope.show(
        outcome: ConnectOutcome,
        toTrust: (origin: String) -> PendingTrust,
    ) {
        // A save that started finishes even after the sheet closed, so show the stored account.
        if (outcome is ConnectOutcome.Connected) {
            onChange()
            reload()
        }
        ensureActive()
        if (outcome is ConnectOutcome.ConfirmHost) pending = toTrust(outcome.origin)
        status =
            when (outcome) {
                is ConnectOutcome.Connected -> ConnectStatus.Connected(outcome.account.name)
                is ConnectOutcome.Failed -> ConnectStatus.Failed(outcome.reason)
                is ConnectOutcome.ConfirmHost -> ConnectStatus.ConfirmHost(outcome.host)
            }
    }

    /** Why [sessionUrl] can't be a JMAP server, or null when it can. */
    public suspend fun checkServer(sessionUrl: String): ConnectFailure? = repository.checkServer(sessionUrl)

    /** The server at [sessionUrl] as a provider, or null when it offers no sign-in in the browser. */
    public suspend fun providerAt(sessionUrl: String): SignInProvider? = signIns?.offeredBy(sessionUrl)

    /** Retries the pending sign-in, trusting only the host the user just approved. */
    public fun trustHost() {
        when (val pending = pending) {
            null -> Unit
            is PendingTrust.Password -> connect(pending.trusted())
            is PendingTrust.Provider -> finishSignIn { trust(pending.origin) }
        }
    }

    /** Drops pending credentials and cancels a connection when its sheet closes. */
    public fun cancelConnect() {
        connecting?.cancel()
        connecting = null
        pending = null
        provider = null
        signIns?.let { scope.launch { it.cancel() } }
        status = ConnectStatus.Idle
    }

    public fun reload() {
        loadingAccounts?.cancel()
        val generation = ++loadGeneration
        loadingAccounts = scope.launch { loadAccounts(generation) }
    }

    private suspend fun loadAccounts(generation: Int) {
        loading = true
        try {
            readAccounts()
        } finally {
            // A cancelled load finishes after its replacement started; only the latest load ends loading.
            if (generation == loadGeneration) loading = false
        }
        retryMissingAddresses()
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

/** The sign-in that goes on once the user trusts its other origin. */
private sealed interface PendingTrust {
    class Password(
        private val draft: JmapAccountDraft,
        private val origin: String,
    ) : PendingTrust {
        fun trusted(): JmapAccountDraft = draft.copy(trustedOrigins = draft.trustedOrigins + origin)
    }

    class Provider(
        val origin: String,
    ) : PendingTrust
}

/** Waits between asks for addresses a server could not tell, longer each time. */
private val ADDRESS_RETRY_DELAYS = listOf(5.seconds, 30.seconds, 2.minutes, 10.minutes)
