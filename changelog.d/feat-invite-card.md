- JMAP calendars: a new module, `com.otusfoss.core:jmap-calendars`, with `Calendar`,
  `CalendarRights`, `CalendarOrder`, `CalendarEvent`, `EventParticipant`, `ParticipantIdentity`,
  `ParseEventsMethod`, and `CalendarEvent.period(zone)`, which gives an event's local start and end.
- JMAP: `JmapCapability.CALENDARS_PARSE`, for servers that read iCalendar files.
- Design system: `InviteStrip`, an invitation above the action bar with its time, how it fits into
  the day, and the answers, described by an `InviteContent`.
- Design system: `InviteCard`, the same invitation grown into the day it falls on, an `InviteDay` of
  `DayBlock`s. The day shows fewer hours when the card would be taller than `maxHeight`.
- Design system: `FolderColor.nearest(css)`, the folder color closest to a server's CSS color.
