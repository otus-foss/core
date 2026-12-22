- JMAP calendars: whole-day events and occurrences start and end at midnight also in zones whose clock
  skips it.
- JMAP calendars: `occurrences` builds a moved occurrence only when it can show, so an old series
  with many of them stays quick.
- JMAP calendars: reminders chosen while leaving the default alerts are no longer lost on save.
- JMAP calendars: answers and removed people or reminders no longer break single occurrences, and
  inviting keeps the event's organizer.
