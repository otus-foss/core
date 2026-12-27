package com.otusfoss.core.accounts.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.accounts.domain.AccountRepository
import com.otusfoss.core.accounts.domain.BrowserReturn
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.FinishedSignIn
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.ProviderSignIns
import com.otusfoss.core.accounts.domain.SignInProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/**
 * The one attempt at a time to connect an account, with a password or in the browser. A run may
 * connect several accounts in a row; [onSaved] runs once after it saved any.
 */
internal class ConnectAttempts(
    private val repository: AccountRepository,
    private val scope: CoroutineScope,
    private val signIns: ProviderSignIns?,
    private val onSaved: () -> Unit,
) {
    var status: ConnectStatus by mutableStateOf(ConnectStatus.Idle)
        private set
    var provider: SignInProvider? by mutableStateOf(null)
        private set

    /** Held in memory only while the user decides about another host. */
    private var pending: PendingTrust? = null
    private var connecting: Job? = null
    private var saved = false

    init {
        // One at a time: the next return may be the answer that the one before it did not bring.
        signIns?.let { scope.launch { it.returns.collect { result -> onReturn(result)?.join() } } }
    }

    fun connect(draft: JmapAccountDraft): Unit = start { attempt(draft) }

    /**
     * Runs [work], which signs in through [attempt] and says how it ended, unless an attempt runs
     * already. A sign-in that waits for the browser gives way to it.
     */
    fun start(work: suspend () -> ConnectStatus) {
        if (status == ConnectStatus.Connecting) return
        connecting?.cancel()
        provider = null
        signIns?.let { scope.launch { it.cancel() } }
        launchRun(work)
    }

    suspend fun attempt(draft: JmapAccountDraft): ConnectStatus =
        settle(repository.connect(draft)) { origin -> PendingTrust.Password(draft, origin) }

    /** Opens the page of [provider] in the browser; what comes back from it goes on by itself. */
    fun signIn(provider: SignInProvider) {
        val signIns = signIns ?: return
        if (status == ConnectStatus.Connecting || status == ConnectStatus.WaitingForBrowser) return
        this.provider = provider
        pending = null
        status = ConnectStatus.WaitingForBrowser
        connecting = scope.launch { signIns.start(provider)?.let { status = ConnectStatus.Failed(it) } }
    }

    /**
     * Until the page of a new sign-in has opened, a return can only come from the one it replaces.
     * It must not end the new one, since any app can send a redirect. Gives the run a redirect starts.
     */
    private fun onReturn(result: BrowserReturn): Job? {
        val opening = status == ConnectStatus.WaitingForBrowser && connecting?.isActive == true
        if (opening) return null
        if (result == BrowserReturn.Resumed && status == ConnectStatus.WaitingForBrowser) status = UNFINISHED
        return (result as? BrowserReturn.Redirected)?.let { finishSignIn { finish(it.uri) } }
    }

    /** A return that no sign-in waits for changes nothing, also not the host that waits to be trusted. */
    private fun finishSignIn(finish: suspend ProviderSignIns.() -> FinishedSignIn?): Job? {
        val signIns = signIns?.takeUnless { status == ConnectStatus.Connecting } ?: return null
        val before = status
        val asked = pending
        return launchRun {
            val finished = signIns.finish()
            if (finished == null) {
                pending = asked
                before
            } else {
                provider = finished.provider
                settle(finished.outcome, PendingTrust::Provider)
            }
        }
    }

    private fun launchRun(work: suspend () -> ConnectStatus): Job {
        status = ConnectStatus.Connecting
        pending = null
        val run =
            scope.launch {
                val result =
                    try {
                        work()
                    } finally {
                        // A save that started finishes even after the sheet closed, so show the stored account.
                        if (saved) {
                            saved = false
                            onSaved()
                        }
                    }
                ensureActive()
                status = result
            }
        connecting = run
        return run
    }

    /** What [outcome] means for the status. The page asks one question, so a run keeps its first. */
    private suspend fun settle(
        outcome: ConnectOutcome,
        toTrust: (origin: String) -> PendingTrust,
    ): ConnectStatus {
        if (outcome is ConnectOutcome.Connected) saved = true
        currentCoroutineContext().ensureActive()
        if (outcome is ConnectOutcome.ConfirmHost && pending == null) pending = toTrust(outcome.origin)
        return when (outcome) {
            is ConnectOutcome.Connected -> ConnectStatus.Connected(outcome.account.name)
            is ConnectOutcome.Failed -> ConnectStatus.Failed(outcome.reason)
            is ConnectOutcome.ConfirmHost -> ConnectStatus.ConfirmHost(outcome.host)
        }
    }

    /** Retries the pending sign-in, trusting only the host the user just approved. */
    fun trustHost() {
        when (val pending = pending) {
            null -> Unit
            is PendingTrust.Password -> connect(pending.trusted())
            is PendingTrust.Provider -> finishSignIn { trust(pending.origin) }
        }
    }

    /** Drops pending credentials and cancels a connection when its sheet closes. */
    fun cancel() {
        connecting?.cancel()
        connecting = null
        pending = null
        provider = null
        signIns?.let { scope.launch { it.cancel() } }
        status = ConnectStatus.Idle
    }
}

private val UNFINISHED = ConnectStatus.Failed(ConnectFailure.SignInUnfinished)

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
