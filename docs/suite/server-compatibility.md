# Server compatibility

What Otus Mail does against real JMAP servers, as of 2026-12-22. Only what ran counts as tested.
The tests are Mail's [live server tests](https://github.com/otus-foss/mail/blob/main/docs/live-servers.md),
run on one machine with made-up accounts. Change this table in the change that changes a result.

| Server | Version | How it ran |
| --- | --- | --- |
| Stalwart | 1.2.2 | From its binary, over http, with header indexing off as shipped |
| Apache James | 3.9.1, in-memory build | `apache/james:memory-3.9.1` |
| Cyrus IMAP | 3.13.8-650-g373ea661b | `ghcr.io/cyrusimap/cyrus-docker-test-server`, accounts outside its default domain |

Fastmail and every other hosted provider are **unverified**.

- **Tested** ran and passed.
- **Fails** ran and did not work. The number points to the reason below.
- **Unsupported** means the server does not offer it, and Mail copes.
- **Unverified** did not run.

## Signing in and reading

| Feature | Stalwart | James | Cyrus |
| --- | --- | --- | --- |
| Sign-in by discovery, capabilities and limits | Tested | Tested | Tested |
| Wrong password refused | Tested | Tested | Unverified (1) |
| Addresses to send from | Tested | Tested | Tested |
| Folders, message list, next page, conversations | Tested | Tested | Tested |
| Filters by read state, flag, forwarded, sender, recipient and order | Tested | Tested | Tested |
| Count of what a filter keeps | Tested | Fails (2) | Tested |
| Size and attachment filters | Tested | Tested | Tested |
| Newsletter filter | Fails (3) | Tested | Tested |
| Bodies and headers, very long bodies | Tested | Tested | Tested |
| Attachment upload and download, missing blob | Tested | Tested | Tested |
| Upload over the server's limit refused before sending | Tested | Tested | Unverified (4) |

## Changing and sending mail

| Feature | Stalwart | James | Cyrus |
| --- | --- | --- | --- |
| Mark read, unread and flagged | Tested | Tested | Tested |
| Move, move back, file in a second folder, not spam | Tested | Tested | Tested |
| Delete for good, empty Trash | Tested | Tested | Tested |
| Show what another client changed | Tested | Tested | Tested |
| Save, replace and discard a draft | Tested | Tested | Tested |
| Send, file the copy in Sent, deliver | Tested | Tested | Fails (5) |
| Mark the original answered after a reply | Tested | Tested | Fails (5) |
| Undo a send | Tested | Fails (6) | Unsupported (7) |
| Schedule a send, send it early | Tested | Fails (6) | Unsupported (7) |

## Rules, contacts, sharing and push

| Feature | Stalwart | James | Cyrus |
| --- | --- | --- | --- |
| Save rules, refuse to overwrite a newer change | Tested | Unsupported | Tested |
| First rule save on a new account | Tested | Unsupported | Fails (8) |
| Rules file new mail | Tested | Unsupported | Unverified (9) |
| Move mail already there | Tested | Unsupported | Tested |
| Out-of-office reply next to rules | Tested | Unverified (10) | Unsupported |
| Add, change and delete a contact | Tested | Unsupported | Tested |
| Read-only shared mailbox | Tested | Unsupported (11) | Tested |
| Account without contacts, Sieve or submission | Fails (12) | Tested | Unverified (13) |
| A separate account id for each capability (14) | Fails (15) | Tested | Fails (5) |
| A refused push subscription is reported | Tested | Tested | Unsupported |
| Create a push subscription and receive a push | Unverified (16) | Fails (17) | Unsupported |

## Limits

Only Stalwart ran with lowered limits.

| Server limit | Result |
| --- | --- |
| 40 objects per `get`, 4 per `set`, 8 calls per request, 100 kB uploads | Tested |
| More folders than `maxObjectsInGet` | Fails: sign-in reports a server error (18) |
| Fewer than 7 calls per request | Fails: refreshing a list reports a server error (19) |

## Not covered

TLS and certificates, OAuth, push delivery, the screens, and anything on a phone. On Android 17,
an app that targets API 37 needs the `ACCESS_LOCAL_NETWORK` permission to reach a server on the
local network. Mail targets API 37 and does not request it, so a self-hosted server on a home
network is likely unreachable there. See
[Android's page](https://developer.android.com/privacy-and-security/local-network-permission).

## Reasons

1. The Cyrus test server accepts any password.
2. James refuses `Email/query` with `limit: 0`, which RFC 8620 allows.
3. Stalwart does not index headers by default, so a search by `List-Id` finds nothing. An admin can
   add `headers` to `indexEmailFields`.
4. The test server's upload limit is too large to exceed in a test.
5. Mail leaves `urn:ietf:params:jmap:mail` out of `using` when it submits, so Cyrus refuses
   `onSuccessUpdateEmail`. This is a Mail bug, and the server is right.
6. James refuses the `HOLDUNTIL` parameter in capitals. It advertises delayed send, so Mail uses it.
7. The server does not advertise delayed send, so Mail does not hold mail on it.
8. A new account reports script state "0" and then refuses it. The next try works.
9. The test delivers its mail by sending from Mail, which fails (5).
10. James offers out-of-office and no Sieve. The test needs rules beside it.
11. James shares mailboxes through its own extension, which Mail does not use.
12. The contacts page offers an import where it should say contacts are not available.
13. Every Cyrus account has all three.
14. The test rewrites the session so each capability has its own account id. No server here does.
15. Mail reads Sieve support from the mail account, so rules show as unavailable.
16. Stalwart refuses endpoints on this machine, and no mail or push may leave it.
17. James refuses the P-256 key in the form RFC 8291 sends it.
18. The sign-in check reads every folder in one call. Stalwart's default limit is 500.
19. A refresh sends seven calls in one request. RFC 8620 suggests servers allow at least 16.
