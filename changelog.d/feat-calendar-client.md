- Design system, breaking: `DayBlock` and `InviteDay` moved from `mail.read.components` to
  `shared.day.components`. Change the imports.
- Design system, breaking: `ComposeField` is `FormField` in `shared.forms.elements`. `RecipientLine` and
  `AddressInput` move to `shared.forms.components`, and `RecipientLine` takes a `style`.
- Design system, breaking: `ComposeTokens` drops `labelWidth`, `labelGap`, `hairlineWidth`, and
  `recipientGap`.
- Design system, breaking: `PickStyle` gains `Check`, a check at the end of the selected row, and
  `ChoiceSheet` takes it as its `style`.
- Design system, breaking: `SidebarInboxEntry` is `SidebarCardEntry` in `shared.sidebar.components`, and
  takes a `badge` and a `density`.
- Design system, breaking: `ThemePhonePreview` takes what the phone shows as its `screen` slot, and
  `ThemePhonePanel` what its panel holds as `content`. Mail passes `InboxPhoneScreen` and
  `InboxPhonePanel`, which draw what both drew before.
- Settings, breaking: `ThemeSettingsScreen` takes a `phoneScreen` slot and an optional `phonePanel` slot.
  Without a `phonePanel` the page keeps its own panel while the phone grows.
- Design system: `calendar/month`, with `CalendarDates`, `WeekStrip`, `MonthGrid`, `MonthCard`,
  `MonthPill`, and `DateSheet`.
- Design system: `DateRoom` with `rememberDateRoomState`, which opens a week into its month and year in
  the control panel. `startsAt` is the stop a screen comes back to.
- Design system: `pageTurn`, the date slider's rule for where a released sideways swipe goes.
- Design system: `TimeGrid`, the hours of one or more days with their `GridBlock`s and whole-day row,
  with `rememberTimeGridScroll` to open it at a time.
- Design system: `AvailabilityGrid`, one day with an `AvailabilityColumn` per person and an outline
  around a proposed time.
- Design system: `Modifier.pinchSteps`, one step per two-finger spread or pinch.
- Design system: `EventRow` and `EventGroup` list events, and `InvitationEntry` is one invitation of a
  list with its organizer, time, and date.
- Design system: `CalendarChip` and `WeekdayPicker` pick calendars and weekdays.
- Design system: `SidebarCalendarEntry` shows or hides a calendar from the sidebar.
- Design system: `SchedulePhoneScreen`, Calendar's Schedule on the phone of a theme preview.
- Design system: `FormRow`, `FormSwitchRow`, and `FormRowStyle` lay out forms, and
  `ValueButton(value, description, onClick)` is a value that opens a picker.
- Design system: `FormField` takes `imeAction`, the keyboard's action key, `Next` by default.
- Design system: `ToggleSwitchButton`, a switch with a touch target and label of its own for a row that
  opens a page when tapped.
- Design system: `HoldMenu` opens a small menu of actions where an element is held.
- Design system: `PageHeading`, the large heading over a part of a page, such as the day its rows are on.
- Design system: `ContactEntry` takes null `taps` for a person that only shows, such as in an event's
  people, and `size`, as `EntrySize`.
- Design system: `DetailRows` takes a `density`; regular rows are tall enough for a button.
- Design system: `FolderColorSwatch` takes a `size`, and `FolderColor` has `mark`.
- Design system: `SidebarHeader` takes a null `onPick` when there is nothing to pick, and then has no
  unfold button.
- Design system: `ActionBar` takes `tabs`, a `BarTabs`, for labelled places such as a calendar's views in
  place of its icon group.
- Design system: an `ActionBar` secondary action without a symbol shows its label as a word in the group.
  When the words leave the primary no room for its label, the group gets a row of its own.
- Design system: at large text, an action bar that follows one with a context is as high as on its own,
  and the date in a bar's `BarToken.Date` stays inside its square.
- Design system: `ExpandingSearchField`, a search button that grows into a field over what a panel header
  holds. The panel title's search mirrors in right-to-left layouts.
- Design system: `DateRangePicker` takes a `latest` day after today and its own `DateShortcut`s.
- Design system: `PanelMotion.resting`, for a room that is always below the control panel's header row.
- Design system: `rememberPanelExpansion` takes `skips`, false for a drag that reaches every stop, and
  `startsAt`. A drag that takes over a panel while it resizes no longer makes what it holds jump.
- Design system: `Modifier.ignoreSecondTap(page)` for `SlidingPages` keeps the second tap of a double tap
  from pressing what came under the finger with the next page.
- Design system: the month pill shortens the month, such as "Oct 2026", where the full name does not fit
  beside Today, at large text or on a narrow phone. A label that rolls to a new one shrinks down to the
  default text size before it fades, and what stands beside it slides along.
- Design system: a `ChoiceSheet` that applies on Done keeps its pick when the options change while it is
  open, and a sheet opened over a page's keyboard no longer keeps the keyboard's space empty.
- Design system: `EmptyState` works inside a page that scrolls, where it used to crash.
- Design system: rows under `DependentSettings` dim their title and value on a page too.
- Design system: text that does not fit fades where it is hidden instead of ending in an ellipsis or
  being cut hard: sidebar entries, `SidebarHeader`, `SectionCaption`, `ScopeRow`, `ValueButton`,
  `FormField`, `SearchField`, `PanelTitle`, the title of a `DayBlockCard`, a person's name in a
  `RecipientLine`, a people filter, and other pills, and both lines of `PersonRow`, `PickRow`,
  `PersonPickRow`, `ContactRow`, and `ContactEntry`. Text over several lines fades at the end of its
  last line.
- Design system: text a caller puts into a `RecipientLine`'s field, such as a chip taken back to edit it,
  has the cursor at its end. The cursor sat at the start.
- Design system, breaking: `SwipeActions` takes its `edgeInset` as `PaddingValues`, because a cutout makes
  one side wider. `Modifier.acrossPageInset` widens a list of swiped rows over a page's side inset and
  `pageSidePadding()` gives each row that inset back, so the band behind it reaches the sides of the screen.
- Design system: at large text, the pills of a `RecipientLine` and a people filter grow with their names, and
  initials follow the text size only as far as their circle holds them.
- Design system: a `view_3_days` symbol, and `otus_calendar_status_icon`, a white calendar drawable for
  Android's status bar.
- Accounts: `ProvidersSheet` with `Provider` values and `PROVIDERS_LABEL`, the sheet each app's first run
  shows.
- Accounts: `JmapAccountRepository` takes the `io` context it reads and writes logins on, as
  `JmapConnections` does.
- Date format: `formatLongDay`, `formatDays`, `DayOfWeek.fullName`, and `Month.shortName` for headings,
  `paddedClockTime` for times in a column, and `firstDayOfWeek(localeIdentifier)`.
- JMAP: `JmapConnections.accounts` lists every account of a login with a capability, and
  `JmapLoginAccount.details` says what the session knows about it. `JmapCapability.PRINCIPALS` and
  `PRINCIPALS_AVAILABILITY` are new.
- JMAP calendars: `CalendarsCapability` says whether the user may create a calendar in an account.
- JMAP calendars: `Calendar` reads every right, the default alerts with and without a time, and
  `isShown`. `calendarPatch` creates, renames, recolors, shows, and hides a calendar, and
  `onSuccessSetIsDefault` makes it the default.
- JMAP calendars: `CalendarEvent` reads places, notes, alerts, drafts, and whether it is the user's own.
  `EventAlert`, `effectiveAlerts`, `participation`, and `isOrganizer` are new. `EventAlert.isReminder`
  says which alerts an app shows and replaces.
- JMAP calendars: `newEvent`, `CalendarEvent.edited`, and `eventPatch` make events and patches of only
  what changed, so what others wrote stays. `SendSchedulingMessages` tells the people.
- JMAP calendars: `Principal`, `principalEmailFilter`, and `GetAvailabilityMethod` with `BusyPeriod` find
  other people and ask when they are busy.
- JMAP calendars: `EventParticipant.isSameAs` ignores `mailto:` and case, and `email` reads the address
  when a participant has no `email` property. An answer finds the user by either address, and reaches the
  occurrences that only an override invites them to.
- JMAP calendars: `CalendarEvent.occurrences` expands a series on the device, and `isRecurring`,
  `recurrence`, and `RecurrenceRule` read how it repeats.
- JMAP calendars: `patchedOccurrence`, `excludedOccurrence`, `patchedSeries`, `endedBefore`, and `splitAt`
  edit one occurrence, all of them, or this and the following ones. Moved, excluded, and edited
  occurrences keep their dates. A counted series moved to a day that some months lack ends on a date
  (`until`) in place of its count.
- JMAP calendars: whole-day events and occurrences start and end at midnight also in zones whose clock
  skips it.
- Design system: back closes an open `Sidebar` before it leaves the page under it.
- Design system: a drag that a `ThemePhonePreview` cannot follow scrolls the page, and one down brings a
  scrolled page back before the phone grows.
- Design system: an `InputField` that `startsFocused`, as in an `InputSheet`, has its cursor after its text.
- Design system: a sheet's title stays clear of its header's actions at large text, and the name of a theme
  card fades out where it is cut.
- Settings: `ThemeChoice.themeTitle` is "System" while the theme takes the device's colors.
- Accounts, breaking: `AccountSetupScreen` takes `avatarsInfo`, the help beside its heading. Without it there
  is no help button. Mail passes the text that was here before.
- JMAP: `LoginProvider` offers an app's logins to the other Otus app, and `AppLoginOffers` reads them. Each checks the
  other's app id and signing key. See decision 0023.
- Accounts: `AccountsState` takes `OfferedAccounts`, and `OfferedAccountsAction` signs in to one of them on
  a tap, or to several picked in a card. `ConnectStep` is the sign-in step of each app's first run, with them in it.
- Avatar: `ResolvedAvatar.toShared` and `sharedAvatar` hand an account's picture to the other Otus app, and
  `rememberOfferedAvatar` in `avatar-ui` shows it.
- Design system: `DockedCard` is a card with a bar docked to its top or bottom edge, and `DockedCardButton` makes
  the bar a button.
- Design system: `NotificationStack` drops example notifications onto a stack, for a first run's notification step.
- Design system: `CalendarAppIcon` shows Calendar's app icon, and `MailAppIcon` takes a `size`.
- Design system: `isShortWindow` says when tall parts that stay in place belong in the scrolling part of a page.
- Design system: `PersonActionButton` is an `ActionButton` with a person's avatar and name after its words.
- Design system: a `Subpage` takes an `action`, an icon button at its header's end.
- JMAP: a `JmapMethod` names the capabilities its own one `extends`, and a request uses those too. `ParseEventsMethod`
  failed on Stalwart when it was a request's only calendar call.
- JMAP calendars: `CalendarEvent.storableProperties` is what `CalendarEvent/set` takes of a parsed event.
