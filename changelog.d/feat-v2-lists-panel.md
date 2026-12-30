- Design system, breaking: chips and pills have no outline. They are filled one step up from what they lie on, and with
  the accent while they are selected. `ChipStyle` and `ChipLook` are gone; pass `role` to `Chip` instead of
  `style = ChipStyle(role)`, and drop `ChipLook.Raised`. `IconPill` no longer takes `fill`.
- Design system, breaking: `IconButtonLook.Outlined` is now `IconButtonLook.Filled`, a gray circle without an outline.
- Design system: the search field of a control panel is `bgLight`, and the pills in its edge keep 12 dp apart.
- Design system: an `AccountStack` shows each picture whole, with the count of the others on its lower edge.
- Design system: a `CountBadge` is 20 dp, bold, and swaps its colors on a selected chip.
- Design system: a `SegmentedToggle` gives every label the same width unless one does not fit, and writes the selected
  one in bold.
- Design system, breaking: `FilterRowCard` is gone. Put `FilterValueRow`s in `FilterRows`, and lines to type into in a
  `FilterCard`. `FilterValueRow` no longer takes `set`. `FilterGroup` is a labelled group with one wide control.
- Design system: `FormRowStyle.Card` is a line in a `FilterCard`.
- Design system: a `Symbol` without a size takes that of the chip or pill it sits in.
- Design system, breaking: `PeopleLine`, `RemovablePersonChip`, and `LocalEntriesOnRaised` are gone, since nothing used
  them any more.
- Design system, breaking: `PanelTokens.handlePadding` is now `handleTop` and `handleBottom`, and `handleRoom` is the
  height the handle takes with both.
- Design system: `SheetFootnote` and `FilterFolderRow` have no side inset of their own, so they line up with the sheet.
