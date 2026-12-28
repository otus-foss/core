# Recurring events

The package `com.otusfoss.core.jmap.calendars.recurrence` in `jmap-calendars` expands a series on
the device and makes the changes a user asks for. The JSON is JSCalendar as
draft-ietf-jmap-calendars uses it, with one `recurrenceRule` and a `recurrenceOverrides` object
keyed by local date-time. The dates follow RFC 5545 and RFC 7529.

## Reading

| Name | What it gives |
| --- | --- |
| `CalendarEvent.occurrences(from, to, zone)` | Every `EventOccurrence` that touches those days. |
| `CalendarEvent.isRecurring` | Whether the event is a series. |
| `CalendarEvent.recurrence` | The `RecurrenceRule`, or null when there is none or it does not read. |
| `RecurrenceRule.isPlain(start)` | Whether a form with day, week, month, and year can make the rule. |
| `RecurrenceRule.fromJson`, `toJson` | The rule from and to JSON. |

`occurrences` takes both days as part of the range and sorts by start. An event touches a day when
it covers some of it, so one that ends at midnight does not touch the day after. Each occurrence has
the event with its override applied, without the rule and the overrides. Its `recurrenceId` is the
local date-time the edits take, and it stays the same when the occurrence moves. A single event has
none.

- The rule runs in the event's own zone, so 9:00 stays 9:00 across a time change. A time the clock
  skips moves forward, and a time that happens twice means the first. The days of a length count
  from the written time, so a skipped start does not move the end.
- An event or a date that starts outside the years 1 to 9999 is left out.
- A floating event and a whole-day event keep their dates and times in every zone.
- The start is always the first occurrence and counts toward `count`, also when the rule would not
  give it. `until` includes an occurrence at exactly that time.
- A yearly rule with `byMonthDay` and no `byMonth` stays in the start's month, as JSCalendar says.
  RFC 5545 would take every month.
- `skip` decides where 30 February goes. `omit` drops it, `backward` gives the end of February, and
  `forward` gives 1 March.
- An override can change, move, or exclude an occurrence, or add a date the rule does not give. An
  override with a path that does not fit the event, or with a path inside another of its paths, is
  ignored as a whole.
- A date of a series is looked for up to a year before the days it could show on, so one that lasts
  longer shows only in its first year. An invitation can give a date any length, and building every
  date that centuries cover would run the device out of memory.

A rule with `byHour`, `byMinute`, `bySecond`, another calendar system, or anything else the module
does not know reads as null. Such a series, and one that repeats within a day, shows its first
occurrence and what its overrides add. No edit rewrites a rule that reads as null.

A far range costs no more than a near one. The expansion jumps to it, except for a `count` rule
whose periods hold a varying number of dates, such as a monthly one, which it counts from the start.
A test expands 500 series over six weeks, and a warm desktop JVM takes about 30 ms for that.

An override is read from its patch first, and its event is built only when it can show in the range,
so a series whose occurrences were moved for years costs little more than one that never was.

## Editing

The edits are pure functions. They return a `/set` patch of the stored event, and `splitAt` also
returns a new event. They throw `IllegalArgumentException` for an event that is not a series and
for an occurrence the series does not have. Write local date-times in `changes` with seconds, as
`LocalDateTime.Formats.ISO` does.

The patches write `recurrenceOverrides` one key at a time, so an override that another device added
meanwhile stays. A series without overrides gets the whole property. An override that the series has
gets only the properties that differ, so an answer that someone gave for that date meanwhile stays. It
goes whole where a server could not follow: when it was empty, when it has to hold a null, when an
object in it changes, and when the date is deleted. When every override is empty, they go whole. A
series without any override before and after the change gets none in the patch.

A value that is the series' own again leaves the override. An answer to an invitation stays, since the
organizer would not hear about it otherwise.

| The user picks | Function |
| --- | --- |
| Change only this event | `patchedOccurrence(recurrenceId, changes)` |
| Delete only this event | `excludedOccurrence(recurrenceId)` |
| Change all events | `patchedSeries(recurrenceId, changes)` |
| Delete this and future events | `endedBefore(recurrenceId)` |
| Change this and future events | `splitAt(recurrenceId, changes, uid)` |

To delete all events, destroy the event.

### One occurrence

`patchedOccurrence` writes an override. It adds to the one the occurrence has, and it takes a value
out again when it matches the series, so later changes of the series reach it. It refuses what an
occurrence cannot have of its own, such as `recurrenceRule`, `calendarIds`, or `uid`. The patch is
empty when nothing changes. Changes that leave the default alerts keep their `alerts`, also when
they read the same. Stalwart cannot store this, see [calendars](calendars.md).

`excludedOccurrence` marks a date of the rule as `excluded`. It removes an added date instead.

- An excluded occurrence still counts toward `count`, so the series gets no extra one at the end.
- `until` does not change.
- A whole-day occurrence works the same way, under its date at midnight.

### All events

`patchedSeries` takes the changes as made to one occurrence and puts them on the series. The
changes set `recurrenceRule` as a whole, not a path into it.

- A new `start` moves the series by as many days as the occurrence moved, to the new time of day.
  Choosing another day or time for one occurrence does this to all of them, and that occurrence's own
  zone, kind of day, and length come along.
- Every changed property leaves the overrides, so it holds everywhere. They keep the rest, but not what
  they now only repeat, such as a guest list that is the series' own. A moved occurrence returns to
  the series' time when `start` changes. Excluded dates stay excluded.
- People are the exception. An override names a participant by key alone, and one key can be two
  people on two dates, so what the changes do to people goes by person. A person is an address. A
  participant without one, such as a room, is its key.
  - Someone taken off leaves the series and every date that names them. Nobody else leaves.
  - Someone added joins the series and every date. A date that has them already keeps one entry of
    them, with the answer they gave there. A date keeps its own guests.
  - A change about someone the series has, such as being asked again, holds on every date. A change
    about a date's own guest stays on that date.
  - A series without people gains only those who were added, and the organizer.
- Overrides move with the series. In a monthly or yearly series each goes to the new rule's date in
  its own period, and one whose period has none is dropped. An added date at another time of day stays
  where it is, unless it is the edited one. A start that the rule does not give, as another app can
  write it, moves by as many days as the edited date.
- Weekly and daily weekdays turn with the start. A monthly or yearly rule takes the new day of the
  month, month, or numbered weekday, and a fifth weekday becomes the last. Where `skip` had moved
  the edited date, the start's day says what the rule's day is.
- A rule that counts from the end counts from the start once a date moves into the first week of
  another month, so the last Monday of November moved to 1 December gives every first Tuesday.
- A rule whose days cannot move, such as the last weekday of a month, keeps its dates and takes
  only the new time.
- `count` does not change, and `until` moves with the last occurrence, so the series keeps its
  length. Only a rule that keeps its days and gets an earlier start counts one more, for the date the
  start stands in for.
- Where the moved rule also gives dates in months the old one skipped, the count would run out before
  the last moved date. The rule then takes `until` as that date in place of `count`, and keeps the
  extra dates: a series on the 31st moved a day later also falls on 1 March.
- With `skip` set to `forward` and an `interval` above 1, a moved date pushed into the next month
  cannot start the rule. The series starts at the next date that can, and lists the ones before it
  as added dates.
- A whole-day series moves by days. Making a series whole-day puts its overrides at midnight.
- With a new rule, the series starts on the rule's first date from the moved start on, and takes from
  the chosen day what the rule leaves out. Overrides on dates it no longer gives are dropped. Added
  dates stay.
- `{"recurrenceRule": null}` leaves one event at the series' start, without overrides.
- A series keeps one meeting for each `recurrenceId`. A move that brings two to the same one, such as a
  9:00 meeting to 10:00 on a day with an added one at 10:00, throws `IllegalArgumentException`, because
  one of them would be lost. A deleted date gives way to the added one.

### This and future events

`endedBefore` ends the old series. `splitAt` does the same and creates a second series from the
occurrence on. Send both of `SeriesSplit` in one `CalendarEvent/set`.

`endedBefore` returns null when nothing would be left, so destroy the event then. A rule that does
not expand may give more than the module lists, so for one it returns null only at the series' start.

- The rule's `until` becomes the last occurrence before the split, and `count` goes away. A rule
  that does not read, or repeats within a day, keeps its parts and ends one second before the split.
  One with a `count` cannot be split, and both functions throw `IllegalArgumentException`.
- Overrides from the split on are removed one key at a time, by their `recurrenceId`. An earlier occurrence that was
  moved past the split stays.
- If only added dates come before the split, the rule goes and the start is excluded.
- A whole-day series ends at midnight of its last day.

The new event of `splitAt` has the `uid` you pass and no property the server set. The two name each
other in `relatedTo`, with `next` on the old one and `first` on the new one.

- Its first occurrence is the edited one, and the changes hold for all of it.
- It takes the overrides from the split on. They follow the rules of "All events".
- It gets the `count` that is left. `until` moves as it does for all events.
- The rule keeps what the old start gave it. A series on the 31st with `skip` set to `backward`,
  split at 28 February, stays on the 31st.
- With `skip` set to `forward` and an `interval` above 1, a date pushed into the next month cannot
  start the rule. The new series then starts at the next date that can, and lists the ones before
  it as added dates.
- A rule whose days cannot move keeps them. The edited occurrence goes where the user put it, in
  place of the rule's date. In a month or year that the rule's `interval` passes over, the start
  stays on its date and an override moves it there.
- With a new rule, the series starts where the edited occurrence is seen, also when it was moved or
  added, and takes its zone, kind of day, and length. A daily series whose Wednesday was moved to
  Thursday at noon goes on every Thursday at noon. The old rule's dates end there. Later overrides stay
  on their day at the new time while the rule gives that day, and added dates stay where they are.
- `{"recurrenceRule": null}` makes the new event the one occurrence.
- At the first occurrence there is nothing to end, so `following` is null and `patch` changes all
  events. A new rule starts where that occurrence is seen, as above. Without a rule the stored event
  becomes that occurrence, as it looks now.
