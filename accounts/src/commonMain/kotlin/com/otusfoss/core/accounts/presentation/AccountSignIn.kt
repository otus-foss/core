package com.otusfoss.core.accounts.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.accounts.domain.AccountRepository
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/** Runs one sign-in at a time, to one account or several in a row. [onSaved] runs once after it saved any. */
internal class AccountSignIn(
    private val repository: AccountRepository,
    private val scope: CoroutineScope,
    private val onSaved: () -> Unit,
) {
    var status: ConnectStatus by mutableStateOf(ConnectStatus.Idle)
        private set

    /** Held in memory only while the user decides about another host. */
    private var pending: Pair<JmapAccountDraft, String>? = null
    private var running: Job? = null
    private var saved = false

    /** Runs [work], which signs in through [attempt] and says how it ended, unless a sign-in runs already. */
    fun start(work: suspend () -> ConnectStatus) {
        if (status == ConnectStatus.Connecting) return
        status = ConnectStatus.Connecting
        pending = null
        running =
            scope.launch {
                val result =
                    try {
                        work()
                    } finally {
                        // A save that started finishes even after the sheet closed, so show the stored account.
                        if (saved) reportSaved()
                    }
                ensureActive()
                status = result
            }
    }

    suspend fun attempt(draft: JmapAccountDraft): ConnectStatus {
        val outcome = repository.connect(draft)
        if (outcome is ConnectOutcome.Connected) saved = true
        currentCoroutineContext().ensureActive()
        return when (outcome) {
            is ConnectOutcome.Connected -> ConnectStatus.Connected(outcome.account.name)
            is ConnectOutcome.Failed -> ConnectStatus.Failed(outcome.reason)
            is ConnectOutcome.ConfirmHost -> askFor(outcome, draft)
        }
    }

    /** Keeps the first question of a run, as the page asks only that one. */
    private fun askFor(
        question: ConnectOutcome.ConfirmHost,
        draft: JmapAccountDraft,
    ): ConnectStatus {
        if (pending == null) pending = draft to question.origin
        return ConnectStatus.ConfirmHost(question.host)
    }

    private fun reportSaved() {
        saved = false
        onSaved()
    }

    fun trustHost() {
        val (draft, origin) = pending ?: return
        start { attempt(draft.copy(trustedOrigins = draft.trustedOrigins + origin)) }
    }

    fun cancel() {
        running?.cancel()
        running = null
        pending = null
        status = ConnectStatus.Idle
    }
}
