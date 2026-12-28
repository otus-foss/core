# 0021: One rule system for filing, notifications, and categories

Status: **Proposed** on 2026-11-27, revised after two plan reviews the same day. Mail has since
built parts of it, among them the v3 rule block and the Rules page. What Mail does today is in
[Mail's folders guide](https://github.com/otus-foss/mail/blob/main/docs/folders.md#rules) and its
categories in [Mail's categories guide](https://github.com/otus-foss/mail/blob/main/docs/categories.md).

## Problem

Mail sorts mail in two unrelated ways.

- **Folder rules** run on the server as one Sieve block. A rule belongs to a folder and its only
  action is "file into this folder". Folder order decides which rule wins. The Add rule sheet
  offers four of the eight condition kinds the model holds (#203).
- **Categories, pills, and filters** run on the device as views. Categories use a fixed
  classifier, and the per-sender choices stay on one phone.

Settings spreads this over Folders & rules, Mail behavior › Inbox (Pills, Categories, Inbox
shows), the Filter panel page, and the Read view's ⋯ menu. Wanted features have no place to go:
notifications per folder, muting alerts for matching mail (#225), mark-as-read rules (#203),
detailed regex rules, shortening automated mail to the fields that matter, and a later, optional
weighted categorisation.

JMAP has no rules object. The only server rule engine a JMAP client can reach is Sieve, through
`urn:ietf:params:jmap:sieve` (RFC 9661), with one active script per account. Sieve runs only when
mail is delivered, and it sees only the message: no contacts, threads, or device classifier.

## Decision

Mail gets one rule model with two phases. **Arrival rules** run in Sieve on the server when mail
is delivered. **Phone rules** run on the device before mail shows. Both use the same condition
tree and the same editor. The same conditions also serve saved filters (#23) and the test run.

### Principles

1. **Decide before showing.** Arrival rules file mail before delivery. Phone rules run before a
   row joins the list or an alert shows. Mail never appears in one place and then jumps to
   another. Once a row has shown, its category and text stay fixed until the next list load.
2. **Only Sieve files mail.** The device never moves mail because a rule matched.
3. **Never weaken a rule.** A condition the phase cannot run makes the rule unsavable. It is never
   dropped or replaced by a looser match.
4. **A rule runs in one phase.** Each rule is either an arrival rule or a phone rule, decided by
   its actions. Mixing them would put one rule in two orders with two meanings of `stop`.
   Folder notification levels cover the common "file it and keep it quiet" case.
5. **A rule lives with the account it acts on.** Each account's script holds the rules for that
   account's mail, so a server never stores rules about another account's mail.

### The rule

```text
Rule(id, rev, phase, order, enabled, builtIn, when: Condition, then: List<Action>, stop)
Condition = All(list) | Any(list) | Not(condition) | Leaf(field, operator, value)
```

- `phase` is Arrival or Phone.
- `order` is a sortable key within the phase, so moving a rule changes only its own key.
- `rev` counts edits. It decides between copies of the same rule, as described in
  [Storage and sync](#storage-and-sync).
- Condition trees nest at most 3 levels.
- Rules have no on/off switch. To stop a rule, delete it. #203 asked to pause rules; the user
  dropped that on 2026-11-28 because Sieve has no per-rule switch and deleting does the same job.
- `stop` ends processing of the remaining phone rules. Arrival rules have no `stop` switch; see
  [Actions](#actions).
- Rules no longer take their order from the folder tree, so reordering folders never changes
  sorting.

### Conditions

| Condition | Arrival | Phone |
| --- | --- | --- |
| From, To, Cc: address, domain, part before @ | `address` | Yes |
| Subject: is, contains, matches, regex | `header`, `:matches`, `regex` | Yes |
| Any header: is, contains, matches, regex | `header` | Yes, fetched by name |
| Mailing list (`List-Id`) | `header` | Yes |
| Body contains or regex | `body` | No |
| Attachment type or name | `mime`, `foreverypart` | Yes, from `attachments` |
| Size | `size` | Yes |
| Date and time window | `date`, `relational` | Yes |
| Spam score | `spamtest` | No |
| In folder | No | Yes, from `mailboxIds` after filing |
| Sender is someone I know | `extlists`, where the server reads contacts (Stalwart: `:addrbook:default`) | Later |
| Reply in a thread I wrote in | No | Yes, later |
| Category is, relevance is | No | Yes |

- Phone rules never read the body, because the body often arrives after the row shows.
- A phone condition whose data is missing returns **unknown**, and a rule with an unknown result
  does not act.
- "Any header" on the phone needs the header by name. The sync and the new-mail worker build
  their `Email/get` properties from the phone rules, as `header:<Name>:asText`, instead of the
  fixed list in `EMAIL_PROPERTIES`.

### Actions

| Action | Phase | Combines | Sieve |
| --- | --- | --- | --- |
| File into a folder | Arrival | First match wins | `fileinto :mailboxid`, then `stop` |
| Also file, keeping the Inbox | Arrival | Every match | `fileinto :copy :mailboxid` |
| Spam | Arrival | First match wins | `addflag "$junk"`, `fileinto` the `junk` folder, `stop` |
| Mark read, flag, label | Arrival | Every match | `addflag` |
| Forward | Arrival | Every match | `redirect :copy` |
| Notify: normal, quiet, off, priority | Phone | First match wins | |
| Put in category | Phone | First match wins | |
| Relevant for a time, or until a date | Phone | First match wins | |
| Extract fields | Phone | First match wins | |
| Mute thread | Phone | Every match | |

**How arrival rules compile.** The Otus block has two passes.
1. Every matching mark, flag, label, and forward rule runs first, with `addflag` and
   `redirect :copy`. Under RFC 5232, `addflag` changes the flags that later `fileinto` and the
   implicit `keep` store, so these apply wherever the mail lands.
2. File, also file, and Spam rules follow in order. File and Spam end with `stop`, so the first
   match wins, as each folder's block does today. Spam sets `$junk` inside its own block, right
   before its `fileinto`, so the flag cannot leak to other rules.

Sieve's `stop` ends the whole script, so it cannot skip only part of the first pass. Arrival
rules therefore offer no `stop` switch: filing already stops after the first match, and marks,
labels, and forwards always combine. This needs only `fileinto`, `imap4flags`, and `copy`, not
`variables`.

### Storage and sync

- Rules are stored as JSON in the comment line of the Otus block, as `otus-rules-v3`, in the
  script of each account they apply to. Arrival and phone rules both live there.
- A rule that applies to several accounts, such as a phone rule for all accounts or an arrival
  rule for a shared folder, is stored as one copy per account with the same `id`. The editor
  shows it as one row.
- **Copies can differ** when one account's save fails. On reading, the copy with the highest `rev`
  wins, and the editor shows "Not saved in <account>" with a retry. A deleted rule leaves a
  tombstone, its `id` and `rev`, for 90 days, so an account that was offline cannot bring it
  back.
- An account without Sieve keeps its phone rules on the device only.
- **Edit detection.** The JSON line stores a SHA-256 hash of the Sieve the app generated: the
  block's lines without the JSON line, with LF line ends and trailing spaces removed. A reader
  compares this hash with the block, so it can detect hand edits without regenerating the Sieve.
- **Unknown data.**
  - A block marked `otus-rules-v4` or later is read-only.
  - An arrival rule with an unknown kind or field is read-only, because writing it back without
    understanding it could weaken its Sieve.
  - A phone rule with an unknown kind or field stays inert and read-only. Its JSON is written back
    unchanged.
  - Read-only rules show with "Update Otus Mail to change these rules".
- **Older versions.** Versions on `main` today read a v3 block as "changed elsewhere", and
  confirming the prompt would write an empty v2 block over every rule. One release before the v3
  writer therefore ships a guard: a block marked `otus-rules-v3` or later makes that account's
  rules unavailable, with "Update Otus Mail to see and change them", and nothing saves. Older
  versions can still overwrite after the user confirms, which is acceptable while Mail has no
  stable release.
- **Migration.** v2 rules migrate on the first save. Each folder's "any of" rules become one
  arrival rule with an `Any` condition and a file action, ordered by today's folder order. Fields
  such as When's time zone carry over unchanged.
- The block must fit `maxSizeScript` together with the user's own script. The editor shows when a
  rule set would not fit.
- Rules edited on another device show after the next rules load. Push does not subscribe to
  `SieveScript` changes.
- While an account's vacation reply blocks script changes, that account's rules are read-only.
  Other accounts are not affected.

### Regex

Three engines meet here: Sieve `regex` on the server, Kotlin/JVM on Android, and Kotlin/Native on
iOS. Otus parses every pattern itself into one stored form.

- **On the phone**, Otus matches with its own linear-time matcher in common Kotlin, a Thompson
  NFA over the parsed pattern. It behaves the same on Android and iOS and cannot stall, so no
  pattern needs refusing for speed.
- **For Sieve**, the writer emits POSIX extended regex and expands `\d`, `\s`, and `\w` into ASCII
  bracket ranges, since POSIX has none of them.
- **Supported:** literals, `.`, bracket classes and ranges, `\d`, `\s`, `\w`, `*`, `+`, `?`,
  `{n,m}`, alternation, groups, `^`, `$`, and case-insensitive matching.
- **Refused:** lazy quantifiers, lookaround, backreferences, and `\b`.
- **Semantics:** a pattern searches anywhere in the value unless anchored. `.` does not match a
  line break. Case folding and the shorthand classes are ASCII only. Each header value is matched
  separately, after RFC 2047 decoding.
- **Extract** patterns also allow named groups such as `(?<hash>[0-9a-f]{7})`.
- Simple patterns compile to Sieve `:matches` (`*`, `?`), which needs no `regex` extension.
- Every written pattern passes `SieveScript/validate` before a save.

### Running phone rules

Sync and the new-mail worker build `MailFacts` for each new email once: headers, authentication
results, list headers, attachments, size, `mailboxIds`, the preview, extracted fields, and the
category verdict. Phone rules, notifications, categories, and the test run all read these facts.
The current classifier becomes one fact source, and later classifiers plug in the same way.

The Android new-mail worker needs these changes first:
- Fetch the headers the phone rules name, plus `attachments`, `size`, and `mailboxIds`.
- Read the phone rules from a disk cache written on every rules load, since the worker runs
  without the app.
- Read "someone I know" from a persisted list of contacts and addresses the user has written to.
  `JmapKnownPeople` today is a 10-minute memory cache.
- Alert for mail outside the Inbox, and open that folder when the alert is tapped. Today alerts
  cover only the Inbox and always open it.

Category verdicts are made when the list first reads a row, and they stay fixed once shown. Today
an opened message drops its verdict so its body markup counts on the next start; that changes so
markup counts only for mail not yet shown.

**Test run.** The editor evaluates a rule against the device's cached mail and shows how many and
which messages match, with unknowns counted apart. Arrival rules also keep today's "Move the N
already here", which uses `Email/query`.

### Notifications

- Each folder gets a notification level: Normal, Quiet, Off, or From people I know. It is a phone
  rule, "In folder X → notify", that the folder page creates and edits, so the rule list stays
  the single source.
- Phone rules run after filing, so "In folder" sees where an arrival rule put the mail. A mail in
  several folders, as after "Also file", takes the first matching notify rule in phone order.
- **Android channels** are per level, not per folder: Normal, Quiet, and Priority. Android fixes a
  channel's importance when it is created and lets the user change it afterwards, so each level
  keeps one channel the user can tune.
- **iOS** already has a notification extension, but it shows a generic "New mail" for every push
  without fetching mail (see Mail's Apple push guide). Phone notify rules need it to fetch the mail
  with shared credentials and the cached rules. Quiet can lower the alert's interruption level.
  Off needs Apple's `com.apple.developer.usernotifications.filtering` entitlement, which Apple
  grants on request. Until then notify rules are Android-only, and the editor says so.

### Extract

Extract turns structured automated mail into the fields the user picks, such as a commit hash
and a workflow result.

- The user opens a sample mail and selects the parts to keep. Mail builds a pattern from the
  selection. Writing the pattern by hand is the advanced path.
- The Read view applies the pattern to the body. Rows and alerts apply it to the preview, and
  show the fields only when every field is found there; otherwise they show the normal preview.
- The original is always one tap away. The stored mail never changes; Sieve `replace` is not used.
- An extracted field can get a Copy or Open button, like the existing code strip.

### Room for weighted categories

An optional, more opinionated categorisation is planned for later, with groups, subgroups, and
time relevance. The v3 schema reserves room for it, so it needs no second migration:

- Categories are referred to by stable ids, never by name, like `MailCategory.storageValue`. The
  category action holds a path of at most two ids, such as `transactions/subscription`.
- A category verdict has an optional `confidence` from 0 to 1. First match wins until a weighted
  classifier uses it.
- `category is` and `relevance is` (relevant now, expected, done) conditions exist from the start.
- Relevance has a time source: the "Relevant for" action sets a duration or names an extracted
  date field, and the facts pipeline stores the resulting `relevantUntil`.
- Built-in rules have a slot, `first` or `last`. Time-sensitive mail, such as sign-in codes, stays
  a `first` rule, so Primary always shows it, as categories do today. Other built-ins are `last`,
  so the user's rules override them.
- Relevance changes apply on the next list load, never under the user's finger.

### Settings

- **Folders** manages the folder tree: name, nesting, color, and notification level.
- **Rules** has two sections, **When mail arrives** and **On this phone**, each in its own order.
  The sections make clear that order applies within a section, that arrival rules run first, and
  that only phone rules can stop the rules after them. Each row reads as conditions and actions, such as "From @github.com → CI". Blocked
  senders and blocklists (#292) are part of this page.
- A rule for several accounts shows once, with the accounts named on the row.
- A folder's page keeps "Rules that file here" as a shortcut into the list.
- **Categories** stay reachable from Mail behavior › Inbox, beside Pills, and open their section
  of the rules page.
- **Mail behavior** keeps only how lists look and act: pills, the filter panel, and what the Inbox
  shows.

## Revision: one list, placed automatically

On 2026-11-27, after trying the two-section page on a phone, the user chose one list where the
app decides where each part of a rule runs. This replaces principle 4 and the two Settings
sections:

- A rule may hold mail actions and phone actions together. Mail actions compile to Sieve; phone
  actions run in the new-mail check. `stop` is no longer offered in the editor.
- When the phone part needs a test the phone cannot run, the server adds the keyword
  `$otus-<rule id>` to matching mail and the phone checks that keyword.
- Mail actions never fall back to the phone, since filing late breaks principle 1.
- Each rule shows a tag: On server, On this phone, or Server and phone.

## Rejected options

- **An Otus rule server.** It would tie Otus to a service we run and break the
  provider-independent goal.
- **Filing from the device at sync time.** Mail would show in the Inbox and then jump away, and
  two devices could move the same mail.
- **One rules account holding every rule that is not about filing.** Its mark, flag, and label
  rules would run only on that account's mail. Devices could pick different rules accounts, and
  that account's server would store rules about the user's other accounts.
- **Rules that mix arrival and phone actions.** One rule would sit in two orders, and `stop` would
  mean two things.
- **Shortening the stored mail with Sieve `replace`.** It destroys the original, breaks DKIM
  signatures, and every other client would see only the shortened text.
- **Raw Sieve editing.** Still declined, as recorded in the JMAP features guide.
- **The platform regex engines on the phone.** Java's engine backtracks and has no timeout, and
  Android and iOS differ in case folding.

## Open questions

- **Stalwart's regex engine.** Answered from `sieve-rs` 0.7.3 on 2026-11-27: Stalwart compiles
  `:regex` patterns with the `fancy-regex` crate (0.19) when the script is compiled, so a bad
  pattern fails `SieveScript/validate`. It ignores the comparator for `:regex`, so matching is
  always case-sensitive; the writer spells out both cases (`[aA]`). `fancy-regex` backtracks on
  lookaround and backreferences, which the subset refuses. Still open: check other servers, such
  as Cyrus, which use POSIX regex.
- **Vacation reply.** Answered on Stalwart 1.2.2 on 2026-12-21: turning on JMAP `VacationResponse`
  makes the reserved script `managed` the active one, unless the active script includes it. Turning
  the reply off does not start the old script again. Versions before 1.2 name the script `vacation`,
  and it cannot be included. Mail therefore writes `include :personal :once :optional "managed";`
  into the rules script before it turns the reply on, reads the scripts again afterwards, and keeps
  the reply off where both cannot run.
- **Label keywords.** Other mail apps may show a custom keyword raw. Decide the keyword format and
  whether labels ship in the first version.
- **Script size.** Measure how many rules fit Stalwart's default `maxSizeScript`, since phone
  rules now share it.
- **"Reply in a thread I wrote in".** The worker would need thread members on every new mail.
  Decide whether it is worth the extra request.

## Build order

1. A release that shows v3 blocks read-only.
2. Rule model v3, the arrival compiler, the regex parser and matcher, migration from v2, and the
   facts pipeline. No new UI.
3. Android worker changes, folder notification levels, and the Notify action.
4. The Rules page, with both sections, the test run, and regex.
5. Categories as built-in rules, with custom categories.
6. Extract, together with message facts (#28) and saved views (#4).
7. Learning categories from corrections (#239), the optional weighted categorisation, and notify
   rules on iOS.

## Related

Mail issues: #23 reusable filters, #203 rule conditions and mark as read, #225 muting alerts by
pattern, #239 learning categories, #292 blocklists, #28 message facts, #4 saved views.
