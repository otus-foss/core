- Design system: `ThemePhonePreview` takes what the phone shows as its `screen` slot, and
  `ThemePhonePanel` what its panel holds as `content`. Mail passes `InboxPhoneScreen` and
  `InboxPhonePanel`, which draw what both drew before (breaking).
- Design system: `SchedulePhoneScreen`, Calendar's Schedule on the phone of a theme preview.
- Settings: `ThemeSettingsScreen` takes a `phoneScreen` slot and an optional `phonePanel` slot
  (breaking). Without a `phonePanel` the page keeps its own panel while the phone grows.
