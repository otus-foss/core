# 0024: Sign-in with a provider, and how its tokens are kept and renewed

Status: accepted on 2026-12-22 for [Mail #13](https://github.com/otus-foss/mail/issues/13). The
provider step and the error state in account setup were approved before the work began.

## Problem

An app password is a long-lived secret with full access, and some providers prefer or require
OAuth. OAuth adds secrets that change: a refresh token often works only once, so a lost or repeated
refresh can sign the user out. Mail reads and writes from screens, workers, and push at the same
time.

## Decision

**Sign-in.** The app is a public client without a secret or an Otus backend. It opens the provider's
page in the system browser, never in a WebView (RFC 8252), with PKCE `S256` and a random `state`.
The way back is `<application id>:/oauth/<provider>`, one path for each provider.

**Two kinds of provider.**

- A *declared* provider has fixed endpoints and a client id from the build. Fastmail is the only one.
  A build without its client id does not offer it, also not through discovery.
- A *server* is discovered from the typed address (RFC 9728, then RFC 8414). It is offered only when
  it supports codes, `S256`, clients without a secret, and registration (RFC 7591), all over https.
  The app registers itself anew for each sign-in and keeps no list of client ids.

**The waiting sign-in** (state, verifier, client id, endpoints) sits in a protected
`StringMapStore`, because Android may end the app while the browser is in front. There is one at a
time, it ends after 10 minutes, and it is deleted before its code is used.

**A redirect counts only for that sign-in.** Its address, its single `state`, and its issuer
(RFC 9207) must match. One that does not match shows an error and leaves the sign-in waiting, so
another app cannot end it. With no sign-in waiting, a redirect does nothing.

**The grant** (access token, refresh token, expiry, client id, and token endpoints) is one secret of
the login in the `LoginStore`, so its parts never disagree.

**Renewal has one path**, `OAuthRenewals` in `JmapConnections`:

1. One lock for each login, which outlives its connections. Every caller in the process uses it.
2. Inside the lock the saved grant is read again. If someone else renewed it, that one is used.
3. A token is renewed 60 seconds before it ends, or after a 401. The request then runs once more. A
   server does nothing for a request it answers with 401, so this is safe for changes too.
4. `LoginStore.replaceSecret` saves the new grant only while the old one is still there. Nobody gets
   the new tokens before that. If the login was removed or signed in again, the new tokens are
   revoked.
5. A cancelled caller does not stop a renewal that has begun.

**What a failed renewal means.**

| Answer | Result |
| --- | --- |
| `invalid_grant`, `invalid_client`, or `unauthorized_client` | `Unauthorized`. The app asks for a new sign-in, and that refresh token is not sent again. |
| The same with `temporary: true` | `Unreachable`. The login stays, and a later try may work. |
| No connection, a server error, an unreadable answer, or a failed save | `Unreachable`, as above. |

**Removal** deletes the login first and then revokes its tokens (RFC 7009) in the background. A
failure is ignored. Tokens replaced by a new sign-in, or that connected no account, are revoked too.

## Limits

- If the process ends after the server rotated the token and before the save, the next start sends
  the old refresh token. Stalwart 1.2.2 accepted it in a live test. A strict server answers
  `invalid_grant`, and the user signs in again. Mail on the device stays.
- The lock covers one process. An app that adds a second process needs a lock across both.
- iOS has no `SignInBrowser` yet, so it offers no provider.

## Rejected options

- **Tokens in separate entries.** A process that ends between two writes would keep a mixed pair.
- **A timer that renews in the background.** It wakes the device for tokens nobody may use.
- **Saving the grant after its first use.** A crash would lose a token the server already rotated.
- **A claimed https redirect.** It needs a domain with an association file, and none is set up.
