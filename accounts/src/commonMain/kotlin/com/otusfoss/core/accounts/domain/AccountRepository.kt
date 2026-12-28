package com.otusfoss.core.accounts.domain

/** A connected account as the app shows it. */
public data class ConnectedAccount(
    val id: String,
    val name: String,
    val username: String,
    val server: String,
    /** Sending addresses reported by JMAP identities, which may include a wildcard domain. */
    val emailAddresses: List<String> = emptyList(),
    /** The server could not be asked for [emailAddresses], so they may be missing until a later load. */
    val addressesMissing: Boolean = false,
)

/** The account's own mail addresses: its sign-in when that is one, and its sending addresses without wildcards. */
public val ConnectedAccount.ownAddresses: List<String>
    get() =
        (listOf(username) + emailAddresses)
            .map { it.trim() }
            .filter { '@' in it && '*' !in it }
            .distinctBy { it.lowercase() }

public enum class ConnectFailure {
    WrongCredentials,
    NotPermitted,
    InvalidUsername,
    NotJmap,
    MissingService,
    Unreachable,
    Insecure,
    ServerError,
    StorageFailed,

    /** The user said no on the provider's page. */
    SignInDenied,

    /** The user came back from the browser before the sign-in was finished. */
    SignInUnfinished,

    /** The answer from the browser came too late or does not belong to this sign-in. */
    SignInExpired,

    /** The provider does not let this app sign anyone in. */
    ClientRefused,
}

public sealed interface ConnectOutcome {
    public data class Connected(
        val account: ConnectedAccount,
    ) : ConnectOutcome

    public data class Failed(
        val reason: ConnectFailure,
    ) : ConnectOutcome

    /**
     * Sign-in would go to [host], which the user did not enter, with its port unless it is the
     * default. Retry with [origin] trusted to continue.
     */
    public data class ConfirmHost(
        val host: String,
        val origin: String,
    ) : ConnectOutcome
}

public interface AccountRepository {
    public suspend fun accounts(): List<ConnectedAccount>

    /**
     * The [accounts] as the device knows them, without asking a server, so their addresses count as
     * missing. Empty when a repository cannot tell them apart from [accounts].
     */
    public suspend fun savedAccounts(): List<ConnectedAccount> = emptyList()

    /**
     * The account [id] alone, so no other account's server holds it up: as the device knows it while
     * that has an own address, and else with what its server tells. Null when it is not saved.
     */
    public suspend fun account(id: String): ConnectedAccount? = accounts().firstOrNull { it.id == id }

    /** Verifies the server and credentials before anything is saved. */
    public suspend fun connect(draft: JmapAccountDraft): ConnectOutcome

    /** Why [sessionUrl] can't be a JMAP server, asked without credentials, or null when it can. */
    public suspend fun checkServer(sessionUrl: String): ConnectFailure?

    public suspend fun remove(id: String)

    /**
     * Finishes the removals an earlier process did not live to finish. The app calls it as it starts,
     * where it would call [remove].
     */
    public suspend fun finishRemovals() {}
}

/** A local account operation failed; callers may retry without treating it as a server rejection. */
public class AccountStorageException(
    cause: Throwable,
) : Exception("Account storage is unavailable.", cause)
