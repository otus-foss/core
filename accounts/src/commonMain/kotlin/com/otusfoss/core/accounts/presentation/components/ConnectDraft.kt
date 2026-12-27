package com.otusfoss.core.accounts.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.domain.JmapServerAddress
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.accounts.domain.isValidUsername
import com.otusfoss.core.accounts.domain.parseJmapServer
import com.otusfoss.core.accounts.presentation.AccountsState

/**
 * What the user has typed to sign in: the [server], the [username], and the [password], which
 * stays in memory only and is never saved with the screen's state. It also keeps which offered
 * accounts they unticked.
 */
@Stable
public class ConnectDraft internal constructor(
    server: String = "",
    username: String = "",
    unticked: List<String> = emptyList(),
) {
    internal var server by mutableStateOf(server)
    internal var username by mutableStateOf(username)
    internal var password by mutableStateOf("")

    /** The ids of the offered accounts to leave out. */
    internal var unticked by mutableStateOf(unticked)

    private val address: JmapServerAddress get() = parseJmapServer(server)
    internal val sessionUrl: String? get() = (address as? JmapServerAddress.Valid)?.sessionUrl

    /** Whether there is enough to try a sign-in with. */
    internal val ready: Boolean
        get() = sessionUrl != null && isValidUsername(username.trim()) && password.isNotEmpty()

    internal fun connect(state: AccountsState) {
        sessionUrl?.let { state.connect(JmapAccountDraft(it, username.trim(), password)) }
    }

    internal fun toggle(id: String) {
        unticked = if (id in unticked) unticked - id else unticked + id
    }

    /** Leaves only the password of [account] to type. */
    internal fun fill(account: OfferedAccount) {
        // The standard path goes unsaid after a bare host alone, since a longer path is taken as it is.
        val bare = account.sessionUrl.removePrefix("https://")
        val host = bare.removeSuffix("/.well-known/jmap")
        server = if ('/' in host) bare else host
        username = account.username
        password = ""
    }

    internal fun clear() {
        server = ""
        username = ""
        password = ""
    }
}

/** A [ConnectDraft] that survives a recreated screen, all but its password. */
@Composable
public fun rememberConnectDraft(): ConnectDraft =
    rememberSaveable(
        saver =
            listSaver(
                save = { listOf(it.server, it.username) + it.unticked },
                restore = { ConnectDraft(it[0], it[1], it.drop(2)) },
            ),
    ) { ConnectDraft() }
