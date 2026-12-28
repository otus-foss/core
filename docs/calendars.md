# Calendars

The `jmap-calendars` module (`com.otusfoss.core.jmap.calendars`) reads and writes calendars and
events over [`jmap`](jmap.md). It has no UI and no app code, so Mail and Calendar both use it. It
follows draft-ietf-jmap-calendars-32 and JSCalendar (draft-ietf-calext-jscalendarbis-15), and is
checked against Stalwart 1.2.2. [Decision 0022](decisions/0022-calendar-client.md) says why the
client looks like this.

## Types

- `Calendar` with `CalendarRights`, `CalendarType`, and `CalendarOrder`. `isShown` is subscribed and
  visible. `defaultAlerts(allDay)` gives the alerts that events using the defaults get.
- `calendarPatch { name(…); color(…); shown(…) }` is both a new calendar and a patch.
  `onSuccessSetIsDefault(id)`, passed as `extra`, makes it the default.
- `CalendarsCapability`, an account's object for `JmapCapability.CALENDARS`, says whether the user may
  create a calendar there. Read it with `accountCapability`; no right of a calendar says so.
- `CalendarEvent` wraps the event's JSON and reads it by name, so what the module has no name for
  stays. `period(zone)` gives the days or instants it takes.
- `EventParticipant`, `ParticipationStatus`, and `ParticipantIdentity`.
  `event.participation(identities)` finds the user, by calendar address or email. Addresses compare
  without `mailto:` and case.
- `EventAlert`. `before` is how long before the start, or the end (`fromEnd`), it rings. It is null
  for other triggers, which are kept and not shown. `isReminder` marks the alerts an app shows and
  replaces: display alerts at or before the start. `event.effectiveAlerts(calendars)` gives what
  rings.
- `Principal` with `PrincipalType` and `principalEmailFilter`, and `GetAvailabilityMethod` with
  `BusyPeriod`.

- `InvitationFile` puts the event of a calendar file next to the stored copy. It says which is newer,
  whether the event is cancelled, and whether the user is asked to answer. `saving(calendarId, answer)`
  gives the object to create, or the patch when the event is stored. Send either with
  `SendSchedulingMessages`. A guest of single dates of a series is asked about the first of them,
  which `invitedDate(event)` gives. An answer also goes on the dates that have their own, and a
  newer version of a series keeps what the user set on the dates it still has, such as free time.
- `isCalendarFile`, `singleEvent()`, `isPublished`, `isRequest`, `isCancellation`, and
  `isNewerThan(other)` read the files that mail brings. A newer event has a higher `sequence`, or the
  same one and a later `updated`. `isSameOccurrence(other)` compares two recurrence ids as moments
  where both name a time zone.

Reading and writing use the methods of `jmap`: `GetMethod`, `SetMethod`, `QueryMethod`, and
`ChangesMethod`, with `CalendarType`, `CalendarEventType`, `ParticipantIdentityType`, or
`PrincipalType`. `ParseEventsMethod` reads a calendar file. `JmapConnections.accounts` lists every
account that holds calendars.

## Editing

An edit changes a copy, and `eventPatch` gives only what differs:

```kotlin
val moved =
    event.edited {
        time(start, end, zone)
        place("Studio 3")
        askAgain()
    }
val patch = eventPatch(event, moved)
val save =
    SetMethod(CalendarEventType, accountId, update = mapOf(id to patch), extra = SendSchedulingMessages)
```

A new event is `newEvent(calendarId) { uid(…); title(…); time(…) }`, and its `json` is the object to
create. Set a `uid`: the server refuses a second event with the same one, so sending a creation again
cannot double it.

- `time` keeps the zone the event is in and writes the given times there. A floating event stays
  floating. A new event, and one that was whole days, takes the given zone. Whole days have no zone.
  The same period sends nothing, and the same start sends only the new length, so a start that the
  clock skips stays as it is written. A new start that the clock skips moves forward and keeps the
  length of the times given.
- `place` names the first named location, or removes it for a blank name. The others stay.
- `repeat` sets or drops the rule. Dropping it drops the exceptions too.
- `reminders` replaces the alerts that are reminders with ones before the start. Email alerts, other
  triggers, and alerts after the start or from the end stay. It switches the calendar's default alerts
  off, and then each alert gets a new id.
- `people` sets who is invited, by address, and adds the organizer when nobody leads. Participants
  without an address, such as rooms, stay. The event's `organizerCalendarAddress`, when it has one,
  says who leads.
- A new participant gets a key made from their address, such as `p_ruby_40_studio_2e_test` for
  `ruby@studio.test`. Every sign but letters, digits, and `-` is its code in hex, so two devices that
  each invite someone do not write the same path. Someone who has one key on every date
  keeps it. A new location or alert takes no key that an override uses.
- `answer` sets the user's status, also in the occurrences that only an override invites them to.
  `askAgain` sets everyone but the organizer back to unanswered, also the guests that only one date
  has. Both also change the answers those people gave for single occurrences: `answer` writes the new
  one there, and `askAgain` removes them. Removing a participant or an alert removes the paths that
  single occurrences have into it.

A patch replaces whole properties. Two of them are written by their parts, so that a change does not
overwrite what others sent meanwhile: `participants` per person and per field, and an override that
the event has per property (see [recurrence](recurrence.md)). Whole properties are also what servers
accept (see below).

Edits of one occurrence, of this and following ones, and the expansion of rules are not part of
these builders. Changing the start of a series leaves `recurrenceOverrides` keyed by the old times.

## What Stalwart 1.2.2 does

### Accounts, calendars, and rights

- A calendar that someone shares arrives as a further account of the session, with `isPersonal`
  false. Ids are unique within one account only: every account has a calendar `b`. Key stored data by
  account and id. Copies of one event in two accounts share the `uid`.
- A calendar shared for reading starts unsubscribed, with `mayReadItems` and `mayReadFreeBusy`. The
  other person may change its name, color, `isVisible`, and `isSubscribed` for themselves. Creating
  events in it is `forbidden`.
- A created calendar answers with its id and server-set values only. Default alerts are replaced as
  a whole map; a patch inside them is `invalidPatch`.
- `onSuccessSetIsDefault` reports both the new and the old default in `updated`. It also takes
  `#creationId`. An unknown id is ignored without an error.
- Destroying a calendar with events fails with `calendarHasEvent` unless the request says
  `onDestroyRemoveEvents`.

### Events

- The server adds `uid`, `created`, `updated`, `isDraft`, `isOrigin`, and `useDefaultAlerts`. An
  event with participants also gets `organizerCalendarAddress`, and the organizer as a participant
  when the list lacks them. `participants: null` keeps that one participant.
- A rule and a `relatedTo` entry come back without `@type`. Unknown and vendor properties stay.
- A patch cannot create a path: `participants/<key>`, `alerts/<id>`, `locations/<id>`, or
  `recurrenceOverrides/<time>/<property>` under a map or override that does not exist is
  `invalidPatch`, also when the value is null. Send the whole property then.
- An answer for one occurrence is an override with `participants/<key>/participationStatus`. A later
  answer for the series does not replace it, which is why `answer` does.
- The organizer hears about one occurrence only when the change names the answer there. After a removed
  or an empty override they keep the old answer. An answer that equals the one of the series reaches
  them, and the override then comes back as `{}`.
- An empty override on a date the rule gives is dropped. On another date it stays, and it adds that
  occurrence.
- `recurrenceOverrides/<time>` adds, replaces, or removes one override, and null for a missing one
  is accepted. Without a `recurrenceOverrides` property, any such path is `invalidPatch`. The server
  drops the property together with its last override. So a patch that removes the last one is refused
  when it is sent a second time, although the first one was done.
- A whole override replaces `excluded`, so it brings back a date that someone deleted meanwhile. A path
  into an excluded override is accepted and changes nothing: the date stays excluded.
- `recurrenceOverrides/<time>/<property>` changes one property of an override that exists. A property
  that is a path itself is escaped, such as `participants~1<key>`. Null takes the property out, so an
  override that has to hold a null, such as for a person who is off for one date, is sent whole.
- An override comes back as what differs from the series, as deep as both have the same objects:
  `locations` as `locations/<id>/name`, and `participants/<key>` as
  `participants/<key>/participationStatus`. A later null for the object leaves those paths, and they
  are `invalidProperties` once the series loses what they name.
- `useDefaultAlerts` inside an override is refused, and an override that holds only `alerts` is
  dropped without an error. So one occurrence cannot have reminders of its own.

### Invitations

- Nothing reaches others without `sendSchedulingMessages`, and nothing is sent for events in the
  past.
- An invitation lands in the invited person's default calendar with `isOrigin` false and
  `needs-action`. The case of the address does not matter.
- An answer reaches the organizer. The organizer's `updated` does not change, so use `/changes`.
- An update that changes nothing sends nothing, so repeating one does not tell the guests twice.
- `CalendarEvent/parse` gives `method` in lower case, takes `updated` from `DTSTAMP`, and puts a moved date
  of the same file into `recurrenceOverrides`. `id`, `calendarIds`, `isDraft`, and `isOrigin` are null.
- Creating the event of a mailed invitation with the user's answer and `sendSchedulingMessages` tells
  the organizer, for a single event, a series, and a single date.
- Moving an event keeps the answers. Call `askAgain` when the time changes.
- Removing a person or destroying the event leaves their copy with `status: cancelled` until they
  delete it. When an invited person destroys their copy, the organizer sees `declined`.
- The server lets an invited person change the title of their copy. The app must offer no edits
  when `isOrigin` is false.

### Default alerts

While `useDefaultAlerts` is true, `/get` shows the calendar's current defaults as `alerts` and hides
the event's own, which return when the switch goes off. A change of the defaults shows in no event's
`/changes`. So read the calendar's defaults, as `effectiveAlerts` does, and say `alerts` again when
switching off, as `eventPatch` does. In that same patch, an alert under the id of a shown default is
dropped without an error, so `reminders` gives each alert a new one.

### Queries and changes

- An expanded `CalendarEvent/query` gives ids of its own per occurrence, with `baseEventId` and
  `recurrenceId`.
- `ifInState` works for `CalendarEvent/set`: another state is the method error `stateMismatch`. The state
  is the account's, so a change of any event moves it.
- A `sinceState` the server does not know gives no `cannotCalculateChanges`: everything comes back as
  created.
- An account allows expanded queries over at most `P52W1D`, the same span for availability, and 20
  participants per event.

### Other people

- `Principal/query` is `forbidden` unless the administrator allows directory queries, which is off by
  default. When it is on, `email` matches the whole address. That is from Stalwart's source; it was
  not run.
- `Principal/get` without ids lists the user and those who share something with them.
- `Principal/getAvailability` works for any principal id, shared or not. It merges periods that
  overlap or touch and leaves out free and cancelled events. The answer has no `accountId`. An
  unknown id is `notFound`.

So without directory queries, the app knows the free time of those who share with the user, and
nobody else's.
