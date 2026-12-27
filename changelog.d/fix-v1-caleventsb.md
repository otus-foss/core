- Calendar import: an event that names no organizer, or the user as organizer, comes without its guests.
- Calendar import: a cut-off file or a damaged archive entry is named as unreadable, and an archive may unpack
  to 16 MB of calendar text.
- Calendar invitations: an answer for a date the organizer has since removed is refused, and a date moved more
  than a year ahead still asks for an answer.
- Calendar export: added dates keep their times, a yearly series stays in its month, reminders of events without
  length count from the start, and a second export waits for the first save dialog.
- Calendar reminders: less than a minute before reads in seconds.
- Design system: `Modifier.formattingKeys` formats rich text with Ctrl or Cmd shortcuts.
- Design system: `rememberSuggestionKeys` and `Modifier.keptInView` pick from suggestions with the arrow keys,
  Enter, Tab, and Escape, as Mail's recipients and filter people and Calendar's "To" now do.
- Design system: `Announcement` reads a change out to screen readers.
- Mail writing: a failed upload is read out while the keyboard is up, the one address left can replace a From
  address that is gone, the Send later times follow the clock, and Copy signature reaches the last address.
- Mail sending: a draft's files are found again after a restart, thread ids with line breaks stay out of the
  headers, and a cut-off list of submissions no longer counts as not sent.
- Design system: `ChipRole.Button` chips keep their selected look, `IconPill` takes a `role`, and command chips
  no longer read as checkboxes.
- Design system: the open time wheel keeps the chosen time, range pickers name days with weekday and month and
  offer only selectable shortcuts, and an empty search field lets the sidebar swipe through.
- Design system: long contact labels, index previews, addresses, late events, right-to-left folder paths and hour
  lines, the refresh indicator, onboarding examples, and the light letter index stay readable and still.
- Design system: amounts typed in other scripts' digits count, and a recipient taken back gets the cursor after it.
- Design system: `PlainAction`, `RowGroup`, `Modifier.darkSurface` and `ButtonPill(fill)` are removed; see
  `docs/removed-apis.md`.
- Design system: `BarContext.keepsEnd` fades a subtitle that does not fit at its start, so an email address
  keeps its domain.
- Mail sender checks: mail that a signed-in user handed to the server is not verified by a result it carries,
  where the server's trace lines show the sign-in.
- Mail subscriptions: a shared mail provider's address gets an unsubscribe mail only when it is the sender's
  own, a list you left does not count as someone you wrote to, and lists that copy an id stay apart by where
  their unsubscribe goes.
- Mail reading: when a reply goes to another address than the sender's, the reply button shows that address.
