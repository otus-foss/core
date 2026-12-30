- Design system: a sheet opened inside another sheet's content has a back arrow, unless it has a
  `leadingAction`.
- Design system: `ChoiceSheet` takes a `search` text for long lists and `pages` for the sheets its options
  open. A `ChoiceRow` that `opens` one more choice ends in a chevron, as does a `PickMark`.
- Design system: `OrderedChoiceSheet` lists flat rows with a check and a handle instead of cards with
  checkboxes, and is as tall as its rows.
- Design system: `SheetRow` takes a `detail`, a second line that explains it, and a `last` control such as a
  drag handle. A row that `toggles` tells screen readers whether it is checked.
- Design system: `ActionBar` takes `onSurface`, for a bar shown on a card or a sheet. Its empty slot is a
  plain plus.
- Design system: `Modifier.pageCardInset` lines a card up with the bar that floats over a page.
- Design system, breaking: `PreviewCard` takes a `title`, a `description`, and an `onClick`, and draws no
  page sketch. `SketchMarker` is gone.
