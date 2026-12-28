package com.otusfoss.core.accounts.presentation

import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.ConnectFailure

private const val WRONG_CREDENTIALS_MESSAGE =
    "The server rejected this username or password. " +
        "If your account uses two-factor sign-in, use an app password."

private const val UNREACHABLE_MESSAGE =
    "Couldn't reach the server. Check the address and your connection. " +
        "Its certificate must be trusted by this device."

private const val NOT_JMAP_MESSAGE =
    "No JMAP service was found at this address. Check it, or enter the full JMAP session URL."

private const val PASSWORD_ADVICE = "Try again, or connect with an app password."

public fun ConnectFailure.message(service: AccountService): String =
    when (this) {
        ConnectFailure.WrongCredentials -> WRONG_CREDENTIALS_MESSAGE
        ConnectFailure.NotPermitted -> notPermittedMessage(service)
        ConnectFailure.InvalidUsername -> "Usernames can't contain “:”."
        ConnectFailure.NotJmap -> NOT_JMAP_MESSAGE
        ConnectFailure.MissingService -> "This account doesn't offer ${service.name} over JMAP."
        ConnectFailure.Unreachable -> UNREACHABLE_MESSAGE
        ConnectFailure.Insecure -> "The server tried to use an insecure connection, so it was stopped."
        ConnectFailure.ServerError -> "The server returned an error. Try again later."
        ConnectFailure.StorageFailed -> "The account couldn't be saved on this device. Try again."
        ConnectFailure.SignInDenied -> "Access was denied in the browser. $PASSWORD_ADVICE"
        ConnectFailure.SignInUnfinished -> "The sign-in in the browser wasn't finished. $PASSWORD_ADVICE"
        ConnectFailure.SignInExpired -> "The sign-in took too long or was replaced by another. $PASSWORD_ADVICE"
        ConnectFailure.ClientRefused -> "The server doesn't accept sign-ins from this app. $PASSWORD_ADVICE"
    }

private fun notPermittedMessage(service: AccountService): String =
    "The server accepted the sign-in but doesn't allow this account to use JMAP ${service.name}."

/** Asks to trust [host]. With [password], the user typed one, and it is what [host] would receive. */
public fun confirmHostMessage(
    host: String,
    password: Boolean,
): String {
    val sent = if (password) "password" else "sign-in"
    return "This server hands sign-in to $host. Your $sent will be sent there. Continue only if you trust it."
}
