- JMAP calendars: whole-day events and occurrences start and end at midnight also in zones whose clock
  skips it.
- JMAP calendars: `occurrences` builds a moved occurrence only when it can show, so an old series
  with many of them stays quick.
- JMAP calendars: reminders chosen while leaving the default alerts are no longer lost on save.
- JMAP calendars: answers and removed people or reminders no longer break single occurrences, and
  inviting keeps the event's organizer.
- JMAP calendars: ending or splitting a series whose rule does not read now ends it, and no longer
  removes what others wrote for earlier dates.
- JMAP calendars: moving a series keeps moved, excluded, and edited occurrences on their dates, keeps
  the count, starts a new rule on its own first date, and saves overrides one by one.
- JMAP calendars: deleting this and later events of a series that repeats within a day keeps the
  earlier ones when its first event was already removed.
- JMAP calendars: an answer finds the user by email as well as by calendar address, and reaches the
  occurrences that only an override invites them to.
- JMAP calendars: changing the reminders keeps the alerts after the start or from the end.
  `EventAlert.isReminder` says which alerts an app shows and replaces.
- JMAP calendars: moving a counted series on a day that some months lack keeps every occurrence. The
  rule then ends on a date (`until`) in place of its count.
