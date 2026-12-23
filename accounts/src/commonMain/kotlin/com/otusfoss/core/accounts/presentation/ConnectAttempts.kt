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
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/** The one attempt at a time to connect an account, with a password or in the browser. */
internal class ConnectAttempts(
    private val repository: AccountRepository,
    private val scope: CoroutineScope,
    private val signIns: ProviderSignIns?,
    private val onConnected: () -> Unit,
) {
    var status: ConnectStatus by mutableStateOf(ConnectStatus.Idle)
        private set
    var provider: SignInProvider? by mutableStateOf(null)
        private set

    /** Held in memory only while the user decides about another host. */
    private var pending: PendingTrust? = null
    private var connecting: Job? = null

    init {
        signIns?.let { scope.launch { it.returns.collect(::onReturn) } }
    }

    fun connect(draft: JmapAccountDraft) {
        if (status == ConnectStatus.Connecting) return
        connecting?.cancel()
        provider = null
        signIns?.let { scope.launch { it.cancel() } }
        attempt { show(repository.connect(draft)) { origin -> PendingTrust.Password(draft, origin) } }
    }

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
     * It must not end the new one, since any app can send a redirect.
     */
    private fun onReturn(result: BrowserReturn) {
        val opening = status == ConnectStatus.WaitingForBrowser && connecting?.isActive == true
        if (opening) return
        when (result) {
            is BrowserReturn.Redirected -> finishSignIn { finish(result.uri) }
            BrowserReturn.Resumed -> if (status == ConnectStatus.WaitingForBrowser) status = UNFINISHED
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
        if (outcome is ConnectOutcome.Connected) onConnected()
        ensureActive()
        if (outcome is ConnectOutcome.ConfirmHost) pending = toTrust(outcome.origin)
        status =
            when (outcome) {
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
