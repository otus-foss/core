- Settings: search results are one list, best first, and each names the pages and the section that lead to it.
  `SettingsItem.place` holds that line. The heading over each page's results, `SettingsGroupHeader`, is gone.
- Settings: an `ActionRowSpec` row ends in a chevron.
- Design system: the question mark of a `SettingsSection` stands at the end of the title's line.
- Design system: the selected part of a `SegmentedToggle` takes the accent, and its track the color of a control on what
  it lies on.
- Design system: `PlainButton`, a wide button without a fill for the second thing to do at the end of a sheet.
- Design system: `EmptyNote`, the one line of a page with nothing to list.
- Design system, breaking: `ChangeLogSheet` takes its buttons as `UiAction`s and the `release` it leads to, and its
  `pages` holds the changelog. Its lines have no bullets.
- Design system: a `ChangeLogHistorySheet` marks the release the app runs with "Installed" instead of a panel around
  that release and the older ones.
- Design system: `SettingPageRow`, `PreviewCard`, `PersonRow`, `SheetRow`, and the rows of an `OptionsMenu` end in the
  same 14 dp `text2` chevron.
- Avatars: the photo choices of an `AvatarSheet` run across the sheet and show a check, without a gray fill.
- Design system: color swatches are 36 dp in a 48 dp target, and the check on one takes the color that reads best on
  it. A `SymbolSwatch` is 52 dp and turns to the accent while selected. `ThemeTokens.swatchTargetWidth`,
  `swatchRingSpace`, and `onSwatch` are gone.
- Design system: a `SheetRow` that grows past its least height keeps 8 dp above and below its text.
- Design system: the action of a `PageNotice` takes `OtusColors.readableAccent`, which is `text1` where the user picked an
  accent text too dim to read.
- Settings: "Customize colors" counts the shades of an own accent as changed. `ThemeChoice.changedColors` holds the count.
