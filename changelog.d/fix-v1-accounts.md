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
