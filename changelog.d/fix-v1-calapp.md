- Design system: `DateRangePicker` takes a `weekStart`, the first day of its weeks. It stays Monday.
- Storage: `SealedMapStore` takes `adoptsUnsealed`. An app that sealed its stores from the start passes
  false, and building them no longer loads the key.
- Design system: `ListSheet` content that scrolls itself no longer always takes the whole height. A short
  lazy list makes a short sheet; content that fills its room, such as a date picker, is as before.
- Design system: a `ChoiceSheet` with Done restores the picked option, also when the options moved
  meanwhile. It restored the row it was on.
- Avatars: `shownName(name, address)` gives the name to show for an address, and the address when the
  name reads as another one. It came from Mail.
- Mail dates: a visit stays when a later mail denies giving up the place, accepts a booking or its
  fee, or charges for missed visits, and when a confirmation thanks for the request or promises news
  of something else. A moved delivery, a change to an account and a count of days give no date, a
  priced invoice that arrived leaves the bill due, and a table is read past its eighth row.
- Calendar: calendars that share a name now show which account they belong to when you pick one.
- Calendar: the event form now says why Save is off when a deleted series has a repeat that can't be saved again, and offers to change it.
- When one avatar replaces others, accounts that share an address now show their names.
- Mail: hold an attached image that couldn't upload to retry or show it in the message.
- When you copy accounts from the other Otus app, ones that read the same now show their server.
