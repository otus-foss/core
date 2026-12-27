- JMAP calendars: one date of a series that lasts over a year is looked for only that far back, so an
  invitation with such a date no longer runs the app out of memory.
- JMAP calendars: `participation` and `EventBuilder.answer` take the guest with the user's calendar address,
  and go by email only when no guest has it.
- JMAP calendars: an override with a path inside another of its paths is ignored whole.
- JMAP calendars: an edit of a series without overrides no longer removes those that others added meanwhile.
- JMAP calendars: `EventBuilder.repeat(null)` also drops dates that no rule gives.
