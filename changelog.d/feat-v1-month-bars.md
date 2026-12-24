- Design system, breaking: `CalendarDates` takes `events`, a list of `DateEvent`, in place of `dots`. An event
  that is `joined` is one line under its days, and a day is heard with the names of its events.
- Design system: a `DateRoom` that rests on its month opens on `DateStop.Events`, the month as tall as the page
  with every event as a bar with its name. `DateRoomState.opens` says whether a room opens at all, and `alone`
  how far the page under it fades out. A room closes by itself when `restsAt` changes.
- Design system: `MonthPill` with arrows takes the `room` it stands over, for a screen reader to open and close.
- Design system: a day of the open month with more events than fit says how many more in its last row, such as "+2".
