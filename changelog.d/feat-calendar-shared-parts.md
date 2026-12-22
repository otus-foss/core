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
