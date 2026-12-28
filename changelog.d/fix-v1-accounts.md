- Accounts: `confirmHostMessage` takes whether the user typed a password, and then names it as what the
  other host would receive.
- Accounts: a browser answer that arrives while the one before it is still read is no longer dropped, and a
  stray sign-in link leaves the host that waits to be trusted.
- Accounts: `OfferedAccountsAction` takes `shown`. `ConnectStep` moves a card of many accounts into the part
  that scrolls, keeps which accounts are unticked, and fills in a server's whole path after a failed copy.
- Design system: `isShortWindow` takes the height that a part which stays would take.
- JMAP calendars: one date of a series that lasts over a year is looked for only that far back, so an
  invitation with such a date no longer runs the app out of memory.
- JMAP calendars: `participation` and `EventBuilder.answer` take the guest with the user's calendar address,
  and go by email only when no guest has it.
- JMAP calendars: an override with a path inside another of its paths is ignored whole.
- JMAP calendars: an edit of a series without overrides no longer removes those that others added meanwhile.
- JMAP calendars: `EventBuilder.repeat(null)` also drops dates that no rule gives.
- JMAP calendars: an event that starts outside the years 1 to 9999 is left out in place of ending the app, a
  length such as `PT` no longer reads as none, and fractions of a second and the days after a skipped
  start are counted as JSCalendar says.
- JMAP calendars: `EventBuilder.time` removes `endTimeZone` from whole days, and a start the clock skips keeps
  the length of the times given.
- JMAP calendars: a moved series keeps every meeting. A fixed date moved into a month its interval passes over
  no longer shifts the later ones, dates that `skip` pushes before the new start stay as added dates, added
  dates of a series made whole days start at midnight, and a move onto an added date is refused with a new rule too.
- JMAP calendars: `InvitationFile.invitedDate` gives a guest of single dates the first of them, and
  `saving` answers there. An answer also replaces those of single dates, and a newer file keeps what the user
  set on single dates and takes away a time zone or length it no longer has.
- Accounts: signing in again keeps the login after the account was renamed, and after a browser sign-in that
  spells the username differently from the typed one. `JmapLogin.sessionUsername` holds the server's spelling.
- Accounts: only tokens that no saved login holds are revoked, and a removal or new sign-in waits for a
  renewal that is under way. `JmapConnections.withoutRenewal` and `OAuthGrant.sharesTokenWith` are new.
- Accounts: the browser opens only once the sign-in is saved, a return with two issuers is refused, Fastmail is
  also asked for Out of office, and a removal runs every clean-up step even after one fails.
- JMAP: `AndroidLoginStore` leaves logins as they were after a failed save, and binds each secret to its login
  and server. An older build cannot read a secret bound this way. `replaceSecret` throws when it cannot read
  the saved secret.
- JMAP: logins are offered only to an app with the current signing certificate, and never tokens saved during
  the read.
- iOS: the JMAP client keeps no web cache, and pictures in mail are asked for with a generic User-Agent.
- Avatars: the question before one avatar for every address lists each account's address on its own, asks
  about those not looked up yet, and saves only to the addresses it was asked about. A save that fails
  no longer stays on screen, and a lookup started before a save no longer undoes it.
  `OwnAvatarsState.replaced` and `saveAll` are no longer public API.
- Calendar: an event over several days that one full day of the open month has no room for still shows
  on its other days.
- Calendar: an open month is laid out again when the window is resized, and the year view no longer fills
  a blank day beside a selection that ends a month.
- Calendar: the date sheet scrolls in a short window and moves a pick that is no longer allowed, a
  cancelled swipe turns nothing, the keyboard opens the month from its name, and screen readers are
  offered only the month turns that exist.
- Design system: a screen reader reaches the menu actions of an `AttachmentChip` whose tap retries.
- JMAP: a redirect to another origin is not followed until the user trusts it, also by `isJmapServer`, which counts it
  as a JMAP server, and by `OAuthClient.discover`, which throws.
- Avatars: a sender's website is asked only under an ending of the public part of the Public Suffix List, never at
  `fritz.box`, `speedport.ip`, or `mshome.net`, and on Android not when its name resolves into the local network.
  `AvatarDomainResolver.iconSite`, `AvatarImageLoader.loadFromProxy`, `externalHttpClient`, and
  `leadsIntoLocalNetwork` are new, and `HtmlView` takes `refusesRemote`.
- Avatars: a sender below a suffix of the Public Suffix List's private part, such as `name.github.io`, keeps its
  initials and is asked for no website icon or brand logo.
- Avatars: `FileAvatarStore` takes a `TextCipher`, seals its records, keys their names, and keeps nothing
  while the device has no lasting key. Removing a login empties the avatar cache, public icons included.
- Accounts: a removal the app did not live to finish, or whose clean-up failed, runs again at the next start.
  `AccountRepository.finishRemovals` is new, and `JmapAccountRepository` takes the `removals` store.
- Newsletters: on Android the one-click unsubscribe request is not sent to a name that resolves into the local
  network, and counts as one that did not go through.
