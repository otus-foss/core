- Design system: `CalendarDates` takes the days that are `allowed`. A `DateSheet` mutes the other days and stops at the
  first and last month. Its numbers are in the middle of their fill.
- Design system, breaking: `MonthYearPicker`, `TimeWheelPicker`, and `BirthdayPicker` are sheets. Their action is in the
  header, the close button is gone, and the chosen row of a wheel lies on a gray pill.
- Design system, breaking: `SpecificDatePicker` is gone. Use `DateSheet` with `allowed` days.
- Design system, breaking: `SheetRow` replaces `GroupRow`. It and `PreviewRow` run across the sheet without a card.
- Design system: `ThreadStrip` has no lines or outline and larger rows, and `ThreadMessageRow` takes its `inset`.
