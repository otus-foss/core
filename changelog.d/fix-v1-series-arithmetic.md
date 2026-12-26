- JMAP calendars: `splitAt` with a new rule starts the new series where the edited occurrence is seen, so a date
  moved to Thursday repeats on Thursdays at its new time. It no longer copies the old rule's dates into it.
- JMAP calendars: `patchedSeries` and `splitAt` throw `IllegalArgumentException` for a move that would bring two
  meetings to one `recurrenceId`, where one of them used to be lost.
- JMAP calendars: `EventBuilder.time` leaves the stored start alone when only the end changes, also when the clock
  skips that start or shows it twice.
- JMAP calendars: the key of a new participant is different for every address, such as `p_ruby_40_studio_2e_test`.
