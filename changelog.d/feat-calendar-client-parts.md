- Design system: `ValueButton(value, description, onClick)` is a value that opens a picker.
- Design system: `FormRow`, `FormSwitchRow`, and `FormRowStyle` lay out forms.
- Breaking: `ComposeField` is `FormField` in `shared.forms.elements`. `RecipientLine` and
  `AddressInput` move to `shared.forms.components`, and `RecipientLine` takes `style` and `divided`.
- Breaking: `ComposeTokens` drops `labelWidth`, `labelGap`, `hairlineWidth`, and `recipientGap`.
- Design system: `DetailRows` takes a `density`; regular rows are tall enough for a button.
- Design system: `EventRow` and `EventGroup` list events, and `CalendarChip` and `WeekdayPicker`
  pick calendars and weekdays.
- Design system: `FolderColorSwatch` takes a `size`, and `FolderColor` has `mark`.
- Breaking: `PickStyle` gains `Check`, a check at the end of the selected row, and `ChoiceSheet`
  takes it as its `style`.
- Design system: `SidebarCalendarEntry` shows or hides a calendar from the sidebar.
- Breaking: `SidebarInboxEntry` is `SidebarCardEntry` in `shared.sidebar.components`, and takes a
  `badge` and a `density`.
- Design system: `ActionBar` takes `tabs`, a `BarTabs`, for labelled places such as a calendar's
  views in place of its icon group.
- Design system: a `view_3_days` symbol.
- Design system: a sidebar entry's label that does not fit fades out, also in Mail.
- Design system: a `FormField` whose text does not fit fades on the side where it is hidden.
