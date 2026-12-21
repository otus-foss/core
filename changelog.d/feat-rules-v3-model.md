- Design system: `DropdownPanel`, a dropdown's surface, header, and scrolling rows without the
  popup, for screens that place the list themselves.
- Design system: `AmountField`, a number on the decimal keyboard with a unit button that lists
  the other units.
- Design system: menus and dropdowns scale in from the corner that touches their anchor.
- Design system: `InfoExample` and `InfoText` examples, listed under the explanation in
  `InfoTip`'s sheet; a sheet opened from another fits its content.
- Design system: single choices show only the `selectedFill`, animated; `PickStyle.Fill` is the
  default, and the radio `Mark` style, `atStart`, and `PickTokens.markDot` are gone.
- Design system: `ChoiceRow(indent, action)` and `ChoiceAction`, a nested row and a trailing
  button; `ChoiceOptions(bundle)` groups options, and rows grow and shrink as options change.
- Design system: `FolderColor` is a class with three steps per base color (`step`, `steps`,
  `root`, `next`, `MAX_STEP`), stored as names such as `Orange.2`; red is less pink.
- Design system: `RuleChip(sentence)`, which reads like a line of `RuleSummary`, and
  `symbol_palette_add`.
- Design system: a sheet opened from inside another sheet's content becomes a page of it: the
  content cross-fades with a blur and the height moves to fit, and Back closes the page first.
  `SheetFrame(fitsContent)` is gone, since a page always fits its content.
- Design system: a sheet header's done action is a check that screen readers hear by its label,
  and `SheetHeaderAction(icon)` shows an icon in place of its label, such as the trash for Delete.
  `SheetFrame(doneIcon = null)` keeps the label, for an action a check would misname, such as Undo.
- Design system: smaller chevron symbols (`chevron_left`, `chevron_right`, `expand_more`,
  `expand_less`), a 26 dp panel back chevron, and `StripTokens.chevronEnd`, which lines up every
  strip's chevron; `ReadTokens.slimEnd` is gone.
- Design system: a dropdown fades at the bottom while it has more rows to scroll to, and `PickerChip`
  works without avatars.
- Design system: a sheet ignores touches while it slides away, so Delete cannot follow Save.
