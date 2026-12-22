- Design system: `ThemePhonePreview` takes what the phone shows as its `screen` slot, and
  `ThemePhonePanel` what its panel holds as `content`. Mail passes `InboxPhoneScreen` and
  `InboxPhonePanel`, which draw what both drew before (breaking).
- Design system: `SchedulePhoneScreen`, Calendar's Schedule on the phone of a theme preview.
- Settings: `ThemeSettingsScreen` takes a `phoneScreen` slot and an optional `phonePanel` slot
  (breaking). Without a `phonePanel` the page keeps its own panel while the phone grows.
- Accounts: `ProvidersSheet` with `Provider` values and `PROVIDERS_LABEL`, the sheet each app's
  first run shows.
- Design system: `PageHeading`, the large heading over a part of a page, such as the day its rows are on.
- Design system: `Modifier.ignoreSecondTap(page)` for `SlidingPages` keeps the second tap of a double tap
  from pressing what came under the finger with the next page.
- Design system: at large text, an action bar that follows one with a context is as high as on its own.
  It kept room for the context that had faded out, and beside tabs passed it on to the next bar.
- Design system: a `SearchField` whose text does not fit fades on the side where it is hidden, as a
  `FormField` does.
- Design system: text over several lines that does not fit fades at the end of its last line, such as a
  `PanelTitle` or the title of a `DayBlockCard`. It ended in an ellipsis or was cut hard.
- Design system: at large text, the month pill keeps its year. A label that rolls to a new one shrinks
  down to the default text size before it fades, and what stands beside it slides along.
- Design system: a sheet opened over a page's keyboard no longer keeps the keyboard's space empty.
