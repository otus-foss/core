# 0022: The Calendar client on shared foundations

Status: **Proposed** on 2026-12-21. The user asked for the whole client in one overnight run and
could not be asked, so the choices below are the orchestrator's. The work packages are in
[Calendar's plan](https://github.com/otus-foss/calendar/blob/main/docs/plans/calendar-client.md).

## Problem

Calendar is a scaffold with one screen. Its design is finished in Figma (page "Calendar · Rebuild"),
and Mail already has the interactions it should share: the control panel, the action bar, the
sidebar, sheets, toasts, accounts, and settings. Calendar needs those parts, a calendar protocol
layer that works offline, and a few new components, without a second design system or a second copy
of Mail's code.

## Decision

### Protocol in `jmap-calendars`

`jmap-calendars` stays the only module for JMAP Calendars (draft-ietf-jmap-calendars-32). It gains
what both apps can use and nothing about screens or storage:

- every right of a calendar, and `Calendar/set` with the default calendar
- the recurrence rule as a type, and `occurrences(range, zone)`, which expands a series on the device
- edits of a series as pure functions: all events, one occurrence, or this and the following ones
- alerts, participants, answers, and scheduling messages
- `Principal/query` and `Principal/getAvailability`

Events keep their whole JSON, and every edit is a patch, so properties the apps do not know survive.

**Calendar expands series on the device.** The server can expand them too, and Mail asks it to for
the day of an invitation. Calendar must also work offline and draw any month at once, so it syncs
each event once with `CalendarEvent/changes` and expands only the days it shows.

### Screens

Decision 0018 decides where a component goes. A part moves from `mail` to `shared` when Calendar
needs it: the day blocks and their placement, the color bar, the form line and its field, the
recipient line, and the large sidebar entry. Mail changes only its imports.

New parts that only Calendar uses go to a `calendar` group: the week, month, and year views, the
event row, the time grid, the availability grid, the calendar chip, and the weekday picker.

Two shared components grow, because their job already fits:

- `ActionBar` takes labelled `tabs` in place of its icon group, for the view switch.
- `ContextPanel` takes a resting room under its header row, for the week strip. Its stops then add
  to that height: week, month, year.

### Data in Calendar

Calendar owns its database, its sync, and its queue of waiting changes, as Mail does (decision
0008 keeps databases in the apps). The storage follows Mail's: server objects as sealed JSON by
login, kind, and id, plus named values such as states.

- A change shows at once, is saved in the queue, and goes to the server when it can be reached. A
  change the server refuses is dropped, and the user is told.
- **Undo is a hold.** Deleting an event and answering an invitation show at once, but wait in the
  queue until the toast with Undo has gone. Nothing sent to an organizer has to be taken back. If
  the app closes meanwhile, the change goes out at the next start.
- A pending invitation is a stored event where the user takes part, has not answered, and is not the
  organizer. Calendar needs no access to mail for it.
- When the organizer moves an event, the app asks for answers again by resetting them, because the
  server keeps the old ones.

### Default calendar

The server keeps one default calendar per account. The user picks one for the whole app, so the
choice is saved twice: as that account's default on the server, and as the account to use on the
device. Another device without a choice uses the first account's default.

## What we left out

- **CalDAV** waits for version 2 (Calendar #11), although it is on the whiteboard.
- **Email to attendees, auto-accept rules, and sharing** (Calendar #6, #9, #10) have no design yet.
- **A line for the current time** is not drawn in Figma, so it is not built.
- **OAuth**: Calendar signs in with an app password. Sign-in with a provider
  ([decision 0024](0024-provider-sign-in.md)) is in Mail on Android only.

## Consequences

- Core's change lands first, then Mail's imports and Calendar, all on `feat/calendar-client`.
- Mail can later show recurring invitations and availability with the same functions.
- Series are expanded by our code, so it carries many tests: time changes, leap days, month ends,
  week starts, limits, and exceptions.
