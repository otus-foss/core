# JMAP features in Otus

This guide is for agents and people who design new screens, settings, or actions. It lists each
JMAP capability, data type, and method, and says whether Otus uses it today, has it in progress,
plans it, or has no plan for it. Read it before you add a control that reads or changes server
data.

The library API is in [the JMAP library guide](../jmap.md). Mail's folder, rule, and Read later
behavior is in [Mail's folders guide](https://github.com/otus-foss/mail/blob/main/docs/folders.md).
The v1 plan is the [suite roadmap](https://github.com/otus-foss/mail/issues/9).

The rows on sending, search, sync, attachments, push, contacts, and storage were checked on
2026-12-27. Other rows date from 2026-10-12, so check the app's guide before you design against one.

## Status labels

| Label | Meaning |
| --- | --- |
| Used | On `main` in Mail or Core, with tests. |
| In progress | Written on a feature branch, not merged. Do not design against it as if it shipped. |
| Planned | An open roadmap issue covers it. The design is not settled. |
| No plan | Nothing uses it and no issue asks for it. Propose it in an issue before you design for it. |

## Rules for designing against JMAP

1. **Check the capability before you show a control.** A server that offers mail may not offer
   Sieve, submission, contacts, or calendars. Hide the control, or show why it is unavailable,
   when the session or the account lacks the capability. Rules, for example, need
   `urn:ietf:params:jmap:sieve` plus the `fileinto` and `mailboxid` Sieve extensions.
2. **Resolve the account per capability.** One login can have a different JMAP account for mail,
   contacts, and calendars. Use `JmapSession.accountFor(capability)`. Never reuse the mail account
   id for contacts.
3. **Follow `myRights` and the advertised limits.** Disable or hide actions the server will refuse:
   `mayRename`, `mayDelete`, `mayCreateChild`, `mayAddItems`, `mayRemoveItems`,
   `mayCreateTopLevelMailbox`, `maxMailboxDepth`, `maxSizeMailboxName`, `maxMailboxesPerEmail`,
   `maxObjectsInSet`, and `maxSizeUpload`. A missing right reads as allowed, and the server still
   decides.
4. **Find system folders by role, never by name.** Servers name them differently. Stalwart calls
   them "Sent Items", "Junk Mail", and "Deleted Items". The app names `inbox`, `drafts`, `sent`,
   `archive`, `junk` (shown as Spam), and `trash` itself.
5. **Keep every action inside one account.** A message, folder, or rule belongs to one login. A
   unified view can list several accounts, but a move or a rule cannot cross them.
6. **Know what is local.** Search, filters, pills, swipe choices, and display settings run on the
   device over loaded messages. They do not change the server. Folders, keywords, and rules do,
   and other mail apps see the change.
7. **Do not assume Stalwart.** Otus is developed against Stalwart, but common flows must not depend
   on its quirks. Record a server quirk in the feature's guide, as the folders guide does for the
   reserved `managed` and `vacation` scripts.

## Capabilities

| Capability | Spec | Status | What uses it |
| --- | --- | --- | --- |
| `urn:ietf:params:jmap:core` | RFC 8620 | Used | Session discovery, every request, blob upload and download. |
| `urn:ietf:params:jmap:mail` | RFC 8621 | Used | Account setup check, inbox, folders, message actions. |
| `urn:ietf:params:jmap:submission` | RFC 8621 | Used | Sending addresses and sending in Mail. |
| `urn:ietf:params:jmap:sieve` | RFC 9661 | Used | Rules in Mail. |
| `urn:ietf:params:jmap:contacts` | RFC 9610 | Used | Contact photos, Mail's contacts pages, and a self card per own address for its avatar. Calendar finds people to invite. See [contacts](../contacts.md). |
| `urn:ietf:params:jmap:calendars` | IETF draft | Used | Calendar reads and writes calendars and events with it, and sends and answers invitations. Mail reads and answers invitations, and saves dates found in mail. |
| `urn:ietf:params:jmap:calendars:parse` | IETF draft | Used | Mail reads the iCalendar file of an invitation or a ticket with `CalendarEvent/parse`. Calendar reads invitations that are only in a mail. |
| `urn:ietf:params:jmap:vacationresponse` | RFC 8621 | Used | The out-of-office reply in Mail. |
| `urn:ietf:params:jmap:quota` | RFC 9425 | No plan | |
| `urn:ietf:params:jmap:mdn` | RFC 9007 | No plan | |
| `urn:ietf:params:jmap:websocket` | RFC 8887 | No plan | Push uses Web Push and EventSource. See [push](#push-and-sync). |
| `urn:ietf:params:jmap:webpush-vapid` | RFC 9749 | Used | Google push delivery passes the server's key to the embedded distributor. |
| `urn:ietf:params:jmap:principals` and sharing | RFC 9670 | Partial | Calendar finds other people of the server and asks when they are busy, through `jmap-calendars`. Sharing a calendar is planned ([Calendar #9](https://github.com/otus-foss/calendar/issues/9)). The ShareNotification type and AddressBook `shareWith` patches were removed as unused; see [removed APIs](../removed-apis.md) to restore them. |
| Tasks | IETF draft | No plan | The roadmap defers a task manager. `TaskList/get` appears only in library tests. |

## Session and core

| Feature | Status | Notes |
| --- | --- | --- |
| `/.well-known/jmap` discovery, redirects | Used | https only. A redirect to another host asks the user first. |
| HTTP Basic auth | Used | Sign-in with a server and an app password. |
| OAuth | Used | Sign-in with Fastmail, or with a server that lets apps register, on Android. Fastmail needs a client id in the build. See [decision 0024](../decisions/0024-provider-sign-in.md). |
| Result references in one request | Used | `Email/query` then `Email/get`; `ContactCard/query` then `ContactCard/get`. |
| `ifInState` on `/set` | Used | Saving rules. A `stateMismatch` makes the app reload and ask the user to save again. |
| Blob upload | Used | Sieve scripts, signature images, attachments on drafts, and own-address avatar photos. |
| Blob download | Used | Contact photos, attachments, and inline images. |
| `/changes` | Used | A refresh of mail and contacts reads what changed. |
| `/queryChanges` | Used | Mail refreshes a saved list with it and falls back to `Email/query`. See [Mail's JMAP guide](https://github.com/otus-foss/mail/blob/main/docs/jmap.md#mail-lists-and-the-device-cache). |
| `/copy` | No plan | No cross-account copy or move in the apps. `CopyMethod` was removed as unused; see [removed APIs](../removed-apis.md). |
| `Core/echo` | Library tests only | |
| `maxCallsInRequest` and other request limits | Partial | Mail splits its calls and `/get` ids at the session's limits. The library does not enforce them. |

## Mail

### Mailbox (folders)

| Method or field | Status | Notes |
| --- | --- | --- |
| `Mailbox/get` | Used | Properties: `id`, `name`, `parentId`, `role`, `sortOrder`, `totalEmails`, `unreadEmails`, `myRights`. |
| `Mailbox/set` create, rename, move, delete | Used | Settings › Folders. Only folders without a role can be renamed, moved, or deleted. |
| `isSubscribed` | Used on create only | New folders are created subscribed so IMAP clients list them. Otus never reads it and has no subscribe toggle. |
| `onDestroyRemoveEmails` | Used, always `false` | A folder with mail or subfolders cannot be deleted. The user empties it first. |
| `Mailbox/query` | No plan | Mail reads every mailbox with `Mailbox/get`. |
| `Mailbox/changes` | Used | A refresh reads which mailboxes changed. |
| Shared mailboxes (`isSubscribed`, `shareWith`) | No plan | |

Folder features built on these: the sidebar tree with unread counts, folder pages, the optional
Read later folder (a normal folder without a role, tracked by id), and Combined folders (one
sidebar entry per role across accounts). These are app features, not JMAP features. Another mail
app sees Read later as an ordinary folder.

### Email (messages)

| Method or field | Status | Notes |
| --- | --- | --- |
| `Email/query` | Used | Lists and server search in Mail, sorted by `receivedAt`, 50 rows at a time. |
| `Email/get` | Used | List rows, threads, and open messages. Body values up to 1 MB per part. |
| `Email/set` keyword patch | Used | Read and unread (`$seen`), flagged (`$flagged`). |
| `Email/set` `mailboxIds` patch | Used | Move, Archive, Trash, Read later, rule backfill. Batched within `maxObjectsInSet`. |
| `Email/set` create and destroy drafts | Used | Compose saves to the `drafts` role folder. |
| HTML bodies (`htmlBody`) | Used | Mail renders an open message's HTML body in `HtmlView` with scripts off. Remote images follow the privacy setting. Inline `cid:` images load from their blobs. |
| Headers beyond From and Subject (`to`, `cc`, `messageId`, `references`) | Used | Lists, replies, and the open message. |
| Attachment download | Used | Mail opens and saves attachments. |
| Server-side search (`text`, `from`, `subject` filters) | Used | Mail searches all folders of a scope on the server. |
| `$answered`, `$forwarded`, `$draft` keywords | Used | Drafts carry `$draft`. Sending clears it and sets `$answered` or `$forwarded` on the original. |
| `$junk` and `$notjunk` keywords | Used | A rule's Spam action sets `$junk`. Not spam sets `$notjunk` in its place where the folder allows keywords. |
| Custom keywords as labels | Partial | A rule can add a keyword. Labels in rows still come from folders. |
| `Email/import`, `Email/parse`, `Email/copy` | No plan | |
| `Email/changes`, `Email/queryChanges` | Used | See [Mail's JMAP guide](https://github.com/otus-foss/mail/blob/main/docs/jmap.md#mail-lists-and-the-device-cache). |

### Thread and SearchSnippet

| Type | Status | Notes |
| --- | --- | --- |
| `Thread/get`, `threadId` | Used | Lists show conversations, and the Read view and compose load a mail's thread. Threads stay inside one account. |
| `SearchSnippet/get` | No plan | Search results show the usual row preview. |

### Identity and EmailSubmission

| Method | Status | Notes |
| --- | --- | --- |
| `Identity/get` | Used | Sending addresses, names, and signatures. Needs submission on the session and the mail account. Wildcard identities such as `*@example.org` are kept. |
| `Identity/get` for the From field | Used | Compose loads every account's identities for the Send-from choice. |
| `Identity/set` (names, signatures, reply-to) | Partial | Mail edits names and signatures, one signature per identity as `htmlSignature` and `textSignature`. It does not edit reply-to. |
| `EmailSubmission/set` | Used | Mail sends a stored copy and files it in Sent through `onSuccessUpdateEmail`, after the Undo window the user sets. An outbox keeps mail written offline. |
| Delayed send (`maxDelayedSend`, `HOLDUNTIL`, `undoStatus`) | Used | Undo send and Schedule send hold a message on the server where it allows. Undo cancels with `undoStatus: canceled`. |
| `EmailSubmission/get` | Used | Scheduled and held sends, and delivery failures of sent mail. |

### Sieve (rules)

| Feature | Status | Notes |
| --- | --- | --- |
| `SieveScript/get`, `SieveScript/set` | Used | One script named "Otus Mail" per account, uploaded as a blob. |
| `onSuccessActivateScript`, `onSuccessDeactivateScript` | Used | Running and pausing rules. A server runs one script at a time. |
| `sieveExtensions` | Used | Gates conditions: `regex`, `mime`, `body`, `imap4flags`, `include`. |
| `SieveScript/validate` | No plan | |
| Raw Sieve editing | No plan | Decided against. Rules are edited only through the rule editor. |
| ManageSieve (RFC 5804) | No plan | Listed in the folders guide as an option for IMAP in v2. |
| Rules from reusable filters | Planned | [Mail #24](https://github.com/otus-foss/mail/issues/24). |

### VacationResponse

| Method | Status | Notes |
| --- | --- | --- |
| `VacationResponse/get` | Used | `isEnabled`, the dates, and both bodies, for each account that offers the capability. |
| `VacationResponse/set` | Used | Only the properties that changed. Mail writes a text body and never a subject. |

Stalwart runs one Sieve script at a time and builds the reply into its own, named `managed` since
1.2 and `vacation` before. So that rules keep running, Mail makes the rules script include `managed`
before it turns the reply on, and checks afterwards. A server that cannot run both keeps the reply
off while rules run. See Mail's
[out-of-office guide](https://github.com/otus-foss/mail/blob/main/docs/out-of-office.md).

## Contacts

The `jmap-contacts` library implements every method in this table, and `jscontact` reads and writes
whole JSContact cards. See [contacts](../contacts.md). The Status column shows what the apps do.

| Method | Status | Notes |
| --- | --- | --- |
| `AddressBook/get` | Used | Lists books for the photo lookup and the contacts pages. |
| `ContactCard/query` with `email` filter | Used | Exact address match, per book. |
| `ContactCard/query` with `text` filter | No plan | Recipient suggestions match on the device, over contact cards and recent mail. |
| `ContactCard/query`, other filters and sorts | No plan | The library has every condition of RFC 9610, section 3.3.1. Its sorts (`ContactCardSort`) were removed as unused; see [removed APIs](../removed-apis.md). |
| `ContactCard/get` | Used | Properties: `id`, `addressBookIds`, `emails`, `media`, and `vCard`, which holds the avatar style; retried without `vCard` on `invalidArguments`. Photos come from a blob or a data URI. |
| `ContactCard/set` | Used | Mail creates, edits, and deletes cards, and keeps a self card per own address for its avatar. |
| `AddressBook/set` | Planned | [Mail #8](https://github.com/otus-foss/mail/issues/8), [Mail #6](https://github.com/otus-foss/mail/issues/6), [Mail #19](https://github.com/otus-foss/mail/issues/19). The library has `cardPatch` and `Card.toCreation`; `AddressBookSetMethod` was removed as unused, see [removed APIs](../removed-apis.md). |
| Recipient and attendee suggestions | Used | Compose in Mail and invitees in Calendar. |
| `ContactCard/changes`, `AddressBook/changes`, `ContactCard/queryChanges` | Partial | Mail follows `ContactCard/changes` and `AddressBook/changes`. It does not call `ContactCard/queryChanges`. |
| `ContactCard/copy` | No plan | Cards stay in their account. `CopyMethod` was removed as unused; see [removed APIs](../removed-apis.md). |
| Address book sharing (`shareWith`, Principals) | No plan | The library's `shareWith` patches and Principals (RFC 9670) were removed as unused; see [removed APIs](../removed-apis.md). |

Mail keeps the contacts on the device and reads what changed since.

## Calendars

Mail answers invitations. The [`jmap-calendars` library](../calendars.md) reads and writes calendars
and events, finds other people, asks when they are busy, and has `CalendarEvent/parse`, written
against draft-ietf-jmap-calendars-32. Mail uses it when the account that holds the mail also has
calendars and can parse files; see
[Mail's JMAP guide](https://github.com/otus-foss/mail/blob/main/docs/jmap.md#invitations). It is
checked against Stalwart 1.2.2.

Calendar keeps every account's calendars and events on the device, reads what changed since, and
sends changes from a queue, so it works offline. It expands series itself; see
[decision 0022](../decisions/0022-calendar-client.md) and
[Calendar's storage guide](https://github.com/otus-foss/calendar/blob/main/docs/storage.md). It
shows a calendar someone shared, by the rights the server names. Its Invitations list also has the
invitations that only came as a mail, and an answer from either app counts in both. Planned in the
[Calendar roadmap](https://github.com/otus-foss/calendar/issues/1):

- Sharing a calendar with other people (Calendar #9).

The calendars spec is still a draft. Mail #12 pins the revision to the one the tested server
implements. Reminders stay local to the device and are not server alarms.

## Push and sync

| Feature | Status | Notes |
| --- | --- | --- |
| Push (`EventSource`, `PushSubscription`) | Partial | [Decision 0015](../decisions/0015-push-notifications.md): background check, UnifiedPush, Google FCM, and an experimental always connected mode, with no Otus server. Mail uses `PushSubscription` through `com.otusfoss.core:jmap-push`. EventSource remains planned. |
| Local database and offline queue | Used | Both apps keep their data on the device and send changes made offline later. See [Mail's storage guide](https://github.com/otus-foss/mail/blob/main/docs/storage.md) and [Calendar's](https://github.com/otus-foss/calendar/blob/main/docs/storage.md). |

A screen can show the device's copy at once and offline. Design empty, loading, and error states for
every account on its own, because each login loads in parallel and fails alone.

## Settings: local or on the server

Use this when you add a setting. A setting that changes server data affects every mail app the
user has. A local setting affects only this install.

| Setting | Stored | JMAP effect |
| --- | --- | --- |
| Accounts | Device (protected storage) | Login only. |
| Folders | Server | `Mailbox/set`. |
| Rules | Server | `SieveScript/set`. |
| Read later switch | Device | Turning it on creates a server folder. Turning it off leaves the folder. |
| Combined folders | Device | None. |
| Swipe actions, mark read on open | Device | None. The actions they trigger change keywords and folders. |
| Inbox pills | Device | None. |
| Date format | Device | None. |
| Avatar options (domain icons, external photos) | Device | None. Public image requests send no account credentials. |

No setting syncs between devices or between Mail and Calendar. Mail exports and imports them as a
[settings file](https://github.com/otus-foss/mail/blob/main/docs/settings-file.md), not through
JMAP.

## Updating this guide

Update the status of a row in the same change that adds, removes, or ships the feature. Move a
row from "In progress" to "Used" only when the branch merges to `main`.
