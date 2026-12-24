- Design system: a `PickRow` that fills while selected has a rounded fill, set in from the sheet's sides, and a ticked
  checkbox is filled with the accent.
- Design system: `PickerSearch` is filled instead of outlined, and Clear in a `ListSheet` is quieter than Done.
- Design system: `FilterFolderRow` is 56 dp tall, fills while ticked, and shows its depth by its indent alone.
- Design system, breaking: the content of a `ListSheet` runs from side to side. Pad anything but a `PickRow`, a
  `FilterFolderRow`, a `SheetFootnote`, or a `DateRangePicker` with `sheetInset()`.
- Design system, breaking: `FilterTokens.folderRowHeight` is gone.
- Design system: `FilterValueRow` ends in the same small chevron as a settings row, so `FilterTokens.chevronSize` is gone.
