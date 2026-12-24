- Breaking, design system: `SummaryCard` is now `SummaryRow`. It lies flat on the sheet, brings the sheet's
  inset, and fades a line that does not fit. Its avatar is `SummaryTokens.leadingSize`.
- Breaking, design system: `MoveTokens` and the `size` of `IconPill` are gone. `DestinationPill` and the
  round pill beside it are as tall as every other pill.
- Design system: `PickerSearch` is filled one step up from what it lies on, without an outline.
- Design system: `sheetControlInset()` places a filled control that is as wide as a sheet, such as its search
  field. `ListSheet` places its search with it.
- Design system: `RowDensity.Sheet`, for the folders and other choices of a sheet.
- Design system: a check circle fills in the accent while it is ticked.
- Design system: the folder in a `SuggestedFolderRow` is filled like the person before it.
- Design system: a folder name that does not fit fades out in `FolderPath` and `DestinationPill`.
- Design system: a search field in a `Dropdown` is filled one step up from the dropdown.
- Design system: the rail of a `ContextPanel` ends one `railGap` before its trailing action. A chip that fills the
  rail is 12 dp wider there.
- Design system: `SenderTokens.pillMinWidth`, for a sender's pill whose name gives way to what is beside it.
