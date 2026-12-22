# 0023: Calendar can copy a sign-in from Mail

Status: accepted by the user on 2026-12-22. It changes the sign-in rule of
[Mail #13](https://github.com/otus-foss/mail/issues/13), under which the second app always asked for a fresh sign-in.

## Problem

Someone who uses Mail has already typed their server, username, and app password. Calendar's first run asked for all
three again.

## Decision

On Android, Calendar's first run shows "Continue as Anna" when the installed Mail has one account, and a card to pick
from when it has several. A tap copies the picked logins. Calendar then connects each as if it had been typed: it
checks that the server offers calendars, and saves nothing when that fails.

- **A copy, not a shared login.** Each app keeps its own store. Removing the account in one app leaves the other
  connected. Both use the same app password, so revoking it signs both out.
- **Same channel only.** Dev pairs with dev, nightly with nightly, and stable with stable, by app id.
- **Same signing key only.** A signature permission guards Mail's `LoginProvider`, which also checks the
  caller's app id and key on every call, since the permission alone would let in any app with that key. Calendar checks
  Mail's in the same way before it asks.
- **The password moves only after the tap.** The list holds servers and usernames. Only logins with a password are
  offered, because a token belongs to the app it was issued to.

## Alternatives

- **Copy only the server and username.** The user would still have to find or make an app password.
- **Android's `AccountManager` or a shared user id.** Both tie the apps' accounts together for good, and shared user
  ids are deprecated.

## Consequences

- Nightly and stable need one signing key for both apps. On Google Play that is chosen when an app is created.
- The names in `LoginCalls` and the format of the login list are a contract between installed versions.
- iOS shows no offer yet. It would need a shared Keychain group.
