# Shared settings and accounts

Version 0.3.0 adds two Kotlin Multiplatform libraries used by Mail. Calendar
is unchanged. Both target Android and iOS; screens compose the common design system.

## Settings

`com.otusfoss.core:settings` owns `SettingsScreen`, `AppearanceSettingsScreen`, `ChangelogScreen`,
`LicenseScreen`, `DateFormatSettingsState`, date-format examples, and the settings index. The app
builds the index with `settingsIndex`:
top-level pages with summaries and icons, and inside each page its sections, settings, current
values, options, and subpages. The app decides which pages exist and where they lead. The home
lists the top-level pages. A search finds any page, setting, option, or keyword and groups the
results under their page. Keywords are other words people use for a setting, such as "Dark mode"
for Theme: `setting` and `toggle` take them, and a page names its own with `keywords(...)` in its
content. A query of several words also finds a setting that holds every word in some field, so
"swipe archive" finds the swipe whose option is Archive. Settings and pages that their page shows
disabled go inside `unavailable(reason) { ... }`, and their results show the reason in place of
their section. Opening a result calls the page's callback with the setting's title, and the app
provides it as `LocalFoundSetting` so the row flashes. A setting with no icon of its own shows
its page's icon. `appearanceSections` declares the Appearance page this way, with the app's own
rows such as `appIconRow`, so `AppearanceSettingsScreen` and the app's index show the same rows.

A page can declare its searchable rows once, so its screen and the index cannot drift apart. It
builds a list of `SettingsSectionSpec`s from its state, each with a heading (or none) and rows:
`ToggleRowSpec` for a switch, `ChoiceRowSpec` for a value that opens a sheet, `ActionRowSpec` for
a row that acts at once, such as Export settings, and `PageRowSpec` for a row that opens a page,
whose `content` lists that page's rows for search. Each row holds its
title, icon, description, and keywords with its action; `row.waitingOn(reason)` dims a row that
waits on another setting and shows the reason in place of its description. The screen shows the
list with `SettingSections`, or one row with `SettingSpecRow`, and the index walks the same list
with `sections(...)` or `row(...)`. Previews, editors, and other custom parts stay in the screen
around the list.

`DependentSettings(enabled) { ... }` holds rows that only apply while another setting is set.
Unless enabled, each `SettingRow`, `SettingToggleRow`, and `SettingPageRow` inside stays where it
is, draws its title, icon, value, and switch dimmed, and ignores taps; give it a description that
says what it waits on. Prefer it to hiding the row, so the page keeps its shape and search still
finds the setting.

A row whose description changes while it is on screen, such as one that tells how far a download is,
needs nothing for it: the new words fade in as the row grows or shrinks to them, and a number that
counts changes in place.

A top-level page with `startsGroup = true` stands apart from the pages before it on the settings home, by a gap only. An
app that lists its rows itself, as Calendar does, gives the row `Modifier.settingGroupGap()`.

### Changelog

`ChangelogScreen(read, onBack)` lists everything that changed in an app, newest day first. Each day is a heading in the
user's date format, and each area of the app is a caption over its lines. The page needs no network: `read` returns
`changelog.txt`, a file in the app's resources with a date and a commit title on each line:

```text
2026-12-24 feat(schedule): show events as lines and open the month on their names
```

`changelogDays` reads the file, off the main thread. `changeGroups` turns commit titles into areas and lines, for this
page and for Mail's Update sheet.

`tools/app_changelog.py` writes the file from the `feat`, `fix`, and `perf` commits of the app and Core, up to the
commits that are checked out. Run it from the app's root, beside a Core checkout with its full history:

```sh
GH_TOKEN=$(gh auth token) python3 ../core/tools/app_changelog.py
```

It asks GitHub for the merged pull requests of the three repositories, about ten requests, to learn which branch each
change came from. `GH_TOKEN` is optional, because the repositories are public. These rules decide which of Core's
changes an app lists. Work on the repositories themselves, such as `fix(ci)`, is in no list (`INTERNAL_SCOPES`):

- A change that landed in Core and the app from branches with the same name, within a week of each
  other, keeps only the app's line. An app pull request that is no `feat`, `fix`, or `perf`, such as
  `docs`, does not count as a partner.
- A change that landed in Core and only the other app stays out.
- A change without a partner stays out when every source file it touches sits in the design system's folder for the
  other app, or when its scope names a part only the other app shows, such as `month` for Calendar (`APP_SCOPES`).
- Exact doubles appear once, and the pull request's number is dropped.

The nightly release notes leave the same Core changes out of an app's list by the first three rules.

The file is committed, so a local build has it and Gradle never needs the tool. Nightly builds write it again before
Gradle runs. The tool stops in a shallow clone, whose history would be cut short.

### License

`LicenseScreen(read, sourceUrl, onOtherSoftware, onBack)` shows the license of Otus in full, then the additional
permission for app stores, under a row that opens the app's source code in the browser and a row that opens the
software of others. An app passes `otusLicense` as `read`. The text is `LICENSE` and `LICENSE-EXCEPTION.md` from the
top of this repository. The build copies both into the module's resources, so there is no second copy to keep. The
apps have the same two files, and `otherSoftwareCheck` fails when one differs from Core's.

`licenseBlocks` turns the plain text of a license into titles, headings, paragraphs, and points, because its file breaks
lines at a fixed width that no phone has. It drops rules, boxes, `#` marks, and link addresses, and it keeps every word.
`LicenseWordsTest` checks that for each license in this repository.

### Other software

`OtherSoftwareScreen(read, onOpen, onBack)` lists the software and data of others inside an app, each with the name of
its license. `SoftwareLicenseScreen(name, read, onBack)` shows one's copyright line and the full license. `read`
returns what `readSoftware` makes of `files/other_software.json`, a file in the app's resources. Android and iOS have
a list each, in `androidMain` and `iosMain`, because each contains libraries the other does not.

`tools/other_software.py` writes the lists from three sources:

- What Gradle resolves for the app's Android release and its iOS framework. Test libraries and build tools are not
  part of either.
- `config/software.toml` in Core, for what both apps contain, and in the app, for what only it contains. An entry names
  a project, its license, its copyright line, and the artifacts it covers. Fonts, data, and code inside another library
  have entries too, because Gradle knows nothing of them.
- The license texts, most of them in `LICENSES/`.

After a change to the dependencies or the entries, run this in each app and commit the lists:

```sh
./gradlew updateOtherSoftware
```

`qualityCheck` runs `otherSoftwareCheck`, which fails when an artifact has no entry, when the license in an artifact's
POM is not the one its entry names, or when a list is out of date. It prints a note for an artifact whose POM Gradle
does not hold, as after a restored cache, and leaves that license unchecked. It cannot see code copied into a library
or into Otus, so look for that by hand when you add or update one. An artifact whose license is not clear goes under
`[[unclear]]` with the reason, and the page leaves it out until someone finds out.

`LICENSES/Unicode-3.0-ICU.txt` leaves out the comment signs of its original, and
`LICENSES/BSD-3-Clause-IJG-libjpeg-turbo.txt` puts together the parts of libjpeg-turbo's `LICENSE.md` and `README.ijg`
that apply.

### Stored choices

The theme, app icon, animation speed, and date format are each a `StoredChoiceState<T>`:
`ThemeSettingsState`, `AppIconSettingsState`, `AnimationSettingsState`, and
`DateFormatSettingsState`. Each takes a `StoredChoice` from `com.otusfoss.core:storage`, one text value
under a key in a `KeyValueStore`. The app chooses the file and key; `SharedPreferenceValues` keeps
them in Android shared preferences and `UserDefaultsValues` in iOS user defaults, which go into
backups, so only plain choices such as these belong there. Previews and
tests pass `inMemoryChoice()`. `text` is the choice as the store keeps it and `parse` reads such
text back, so an app can write a choice to a settings file and restore it with `select`.

Selection writes the choice before showing it, so a store that throws leaves the shown choice
unchanged. The platform stores save in the background, with `SharedPreferences.apply()` and
`NSUserDefaults`, so a failed save on disk is never reported, and the new choice may be lost after
a restart.

`com.otusfoss.core:storage` also holds `StringMapStore`, a map read and replaced whole, with
`PreferenceMap` on Android and `FileMapStore`, which iOS uses, and `storedName`, the SHA-256 name
of a value for a file. `MapKeyValueStore` is a `KeyValueStore` on any of them. On iOS what names
people, addresses, folders, views, logins, accounts, calendars, or events goes into files in the
folders `privateFolder` makes in Application Support, which stay out of backups and whose files are
readable only after the first unlock.

### Sealed storage

`TextCipher` seals text an app keeps on the device, so that it cannot be read from the device's
files. `seal` and `open` take a context, such as a store's name or a row's id; text opens only
with the context it was sealed with, so sealed values cannot be swapped. `open` returns null for
text the cipher did not seal or that changed. Sealed text starts with `SEALED_PREFIX`, which
`isSealedText` checks.

- Android: `KeystoreTextCipher` uses AES-256-GCM with a random storage key, kept in app-private
  preferences wrapped by a non-exportable Android Keystore key. Sealing and opening run in the
  process, without a Keystore call per text.
- iOS: `KeychainTextCipher` uses AES-256-CBC with an HMAC-SHA-256 over the context, nonce, and
  sealed bytes, which it checks before decrypting. CommonCrypto has no public AES-GCM. Its keys are
  one Keychain item, on this device only and readable after the first unlock.
- A key that is lost for good is replaced, and what it sealed no longer opens. While the Keystore
  or Keychain only fails to answer, the cipher uses a key for that process and leaves the saved
  one alone. `keyLife` tells which: `First`, `Kept`, or `ProcessOnly`.
- `SealedMapStore` keeps a `StringMapStore` as one sealed value, so its keys are hidden too.
  While the key is `ProcessOnly`, its writes stay in memory, so they never replace what the kept
  key sealed. A `commit` returns false then and changes nothing, so a screen can say that nothing was saved.
- A store saved before sealing began is taken in only when the `SealedMapStore` is built by the
  process that made the device's first key, which is `First` only when the Keystore or Keychain
  key is new as well. No later start can tell such a store from one planted in the app's files,
  so it reads as empty. Build every sealed store when the app starts. An app that sealed its stores
  from the start passes `adoptsUnsealed = false`, and then building one loads no key.
- A saved key that is broken for good, such as one whose IV or Keychain item has the wrong size,
  is replaced like a lost one. On Android a lost Keystore key is deleted and made again. A key
  that could not be saved lasts for this process only, and a Keystore key that start made is
  deleted, so the next start is still the device's first.
- Sealing ties a value to its context, not to a time, so an older sealed copy of a store put back
  in the files still opens.
- `MarkingTextCipher` is for previews and tests. It hides nothing.

Create one cipher per process and share it. Mail seals its mail cache and device stores with it;
see Mail's [storage](https://github.com/otus-foss/mail/blob/main/docs/storage.md#encryption).
`AppearanceSettingsScreen` shows the sections that `appearanceSections` builds. Their Look section
starts with a Theme row that shows the theme's name and opens `ThemeSettingsScreen`, holds the font,
date format, and animation speed, and takes an app's own rows through `look`. Behavior, such as
swipe actions, belongs on a page of the app's own. `ThemeSettingsScreen` shows a phone with the app
on it, from its `phoneScreen` slot (see the [theme preview](designsystem.md#theme-preview)), the
themes as cards, the colors and accent, and a reset to Otus. A choice applies at once and is written
to the theme's `StoredChoice` first. Pass `ThemeSettingsState.palette` to `OtusTheme`.

### Contributors

`ContributorsScreen` shows everyone who contributed to Otus as faces around the one with the most
contributions, and a tap opens a sheet with the way to their GitHub profile. Its row and page share
`CONTRIBUTORS_TITLE`. The app builds one `ContributorsState` per process over a `ContributorSource`:
`GitHubContributors` asks GitHub, without a token, for the contributors of `mail`, `calendar`, `core`, and
`relay-server`, and adds up what each person did. It leaves out bots, names GitHub would not allow, and
pictures from any host but `avatars.githubusercontent.com`, follows no redirect to another host, and sends
nothing for as long as GitHub asks it to wait. Nothing is asked before the page opens, and what
arrived stays in memory, so opening the page again asks nothing. An app that lists the hosts it contacts lists
these two.

## Accounts

`com.otusfoss.core:accounts` owns account models/contracts, JMAP server-address parsing,
`JmapAccountRepository`, `AccountsState`, `AccountSetupScreen`, and `ConnectedAccountRow`.
`ProvidersSheet` answers "Which providers work?" on a first run: each app passes its `Provider`
values and a note, and labels its link `PROVIDERS_LABEL`.
The app supplies its login store, transport, connection cache, coroutine scope, required
`AccountService`, and the `LoginLifecycle`s that follow each login. Screen titles are app
supplied.

`AccountsState` shows the saved accounts at once and asks their servers for the sending addresses
behind. Until those come, `ConnectedAccount.addressesMissing` is true. Wait for it to clear before
removing anything saved for an address.

`LoginLifecycle` (in `jmap`) has four steps, each a no-op unless overridden: `connected` after a
login is saved, `removing` while its credentials still exist, `removeFailed` when a removal stopped
and the login is still saved, and `removed` once it is gone. A `removing` that throws
`LoginLifecycleException` stops the removal, and `AccountsState` shows it as a storage failure. Mail registers its cache, waiting changes, attachments, device data and push, and the
avatar service, so no wrapper repository has to undo a failed removal.

`JmapAccountRepository` notes a removal in its `removals` store before the first step and drops the
note after the last. An app calls `AccountRepository.finishRemovals` as it starts, on the thread it
removes from, so that a removal the process did not live to finish, or whose clean-up failed, runs
again: whole while the login is still saved, and only `removed` once it is gone. Signing in to the
login again drops the note. Every step must be safe to run twice. The second run cannot revoke the
tokens of a login that was already deleted.

`AccountSetupScreen` takes the avatars it shows as an `AccountAvatars` and the avatar editor as a
slot, so `accounts` does not depend on `avatar`. Mail and Calendar fill both from `avatar-ui`. The
accounts come first, then "Address avatars", a row for each address that opens the editor. With
several addresses the first row changes them all, and `avatarsNote` says there where the app shows
the avatars, as in Mail.

Mail defines its service with `JmapCapability.MAIL` and `Mailbox`. Setup checks the advertised
account capability and verifies
`Mailbox/get` before saving credentials, following
[RFC 8620](https://www.rfc-editor.org/rfc/rfc8620.html#section-2) and
[RFC 8621](https://www.rfc-editor.org/rfc/rfc8621.html#section-2).
No calendar or contact service is assumed. The generic contract lets a future consumer choose
its own capability and probe without introducing a provider-specific account flow.

An app that passes `ProviderSignIns` to `AccountsState` also offers sign-in with a provider.
`OAuthSignIns` implements it over a `SignInBrowser`, which the platform supplies, and a protected
`StringMapStore` for the sign-in that waits. Each declared provider, such as `fastmail(clientId)`, is
a button above the fields. A typed server that supports it adds its own button below the Server field.
A failed sign-in says why under its button, which then tries again. The password fields work the whole
time. Without `ProviderSignIns` the form has a server and a password only, as in an app without a
browser. The rules are in [decision 0024](decisions/0024-provider-sign-in.md).

Signing in again as the same user on the same server replaces that login. A browser sign-in also matches a
password login whose typed username the server spells differently, through `JmapLogin.sessionUsername`. A
server may give no username after a sign-in in the browser. The login then shows the account's name, and
`JmapLogin.accountId` alone tells which login it is, so a renamed account keeps it.

HTTPS discovery, HTTP Basic authentication, explicit consent for a redirect, API endpoint, or
blob endpoint on another host, credential redaction, and app-private protected storage retain the existing Mail behavior.
The accounts page hides the form behind "Connect an account". The button opens the design system's
`SheetFrame`, with scrolling fields above the keyboard. A successful connection closes the sheet.
Done, the scrim, Back, and a downward swipe dismiss it and discard the draft. The form holds its
password in memory. Dismissal cancels pending connection work and drops credentials awaiting host
consent. Each
installed app has its own store; sharing the library does not share credentials.

While a page asks for a password or a server address, Android 12 and later hide the windows other
apps draw over Mail and Calendar, through the design system's `HideOverlayWindows`. A password
`InputField` asks for it on its own, and the fields for a server address ask for it themselves. It
needs the `HIDE_OVERLAY_WINDOWS` permission, which the design system's manifest adds to both apps and
Android grants on install. Android 7 to 11 cannot hide them, so there another app that may draw over
others can still cover these fields. No touch filter stands in for it, since one would leave the app
dead to touch under a screen filter. Both apps also keep other apps' screens out of their task on
every version.

`AccountsState` takes the other app's `OfferedAccounts`, which `LoginOfferedAccounts` reads from its `LoginOffers`.
`AccountsState.offers` asks for them, and `OfferedAccountsAction` shows those that are not connected yet: one as a
"Continue as" button, several as a `DockedCard` to pick from, with all of them picked at first. A row goes by the
account's name, or by its username while another has that name, and shows its server's host under it while
another row still reads the same. The app passes the
avatars, as for the account page, from `AccountOffers.picture`, which arrives after the accounts. Connecting copies each login in turn, and one that fails does not stop the rest.
The first that fails fills the form, so it is explained and can be corrected in the same place. Each app
offers its logins, and `ConnectStep`, the sign-in step of both first runs, shows the other's; see [decision 0023](decisions/0023-copy-sign-in.md).
It keeps them above the button that stays at the bottom, and puts them in the scrolling part where that
would leave the fields no room.

Saved mail accounts discover sending addresses through `Identity/get`, following
[RFC 8621, section 6](https://www.rfc-editor.org/rfc/rfc8621.html#section-6). Discovery checks
submission support on both the session and the selected mail account. It never substitutes a
different submission account or requires submission to connect for mail. Rows show distinct
addresses below the account name, omit addresses already used as the name or sign-in, and retain
wildcard identities such as `*@example.org`. Receiving aliases without an identity are not exposed
by this method. Addresses refresh when accounts reload and are not persisted. A network, credential,
or identity error falls back to the saved sign-in and server. A service whose account cannot submit
mail finds no identities.
Each saved login's server is asked at the same time, so the list waits only for the slowest one and
keeps the saved order.

## Boundaries and checks

Feature domain, data, and presentation remain separate. Screens may connect their state;
components take values and callbacks. Neither module knows Mail navigation or folders.
See [decision 0007](decisions/0007-shared-feature-modules.md).

Common tests cover address parsing, verification and storage failures, selected-service probes,
account state, identity discovery and capability checks, and independent date-format preferences. Mail retains Compose integration tests
for settings navigation, persistence, account setup, and connection-to-inbox behavior.
