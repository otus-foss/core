- JMAP calendars: `Calendar` reads every right, the default alerts with and without a time, and
  `isShown`. `calendarPatch` creates, renames, recolors, shows, and hides a calendar, and
  `onSuccessSetIsDefault` makes it the default.
- JMAP calendars: `CalendarEvent` reads places, notes, alerts, drafts, and whether it is the user's
  own. `EventAlert`, `effectiveAlerts`, `participation`, and `isOrganizer` are new.
- JMAP calendars: `EventParticipant.isSameAs` ignores `mailto:` and case, and `email` reads the
  address when a participant has no `email` property.
- JMAP calendars: `Principal`, `principalEmailFilter`, and `GetAvailabilityMethod` with `BusyPeriod`
  find other people and ask when they are busy.
- JMAP calendars: `newEvent`, `CalendarEvent.edited`, and `eventPatch` make events and patches of
  only what changed. `SendSchedulingMessages` tells the people.
- JMAP: `JmapConnections.accounts` lists every account of a login with a capability, and
  `JmapLoginAccount.details` says what the session knows about it.
  `JmapCapability.PRINCIPALS` and `PRINCIPALS_AVAILABILITY` are new.
