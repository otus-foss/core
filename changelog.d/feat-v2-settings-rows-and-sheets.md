- Design system, breaking: `SheetFrame` drops `closeButton` and `doneIcon`, and `InputSheet` drops `confirmIcon`.
  Every sheet has a grab handle, a centered title, and its action as a word in the accent at the end.
- Design system, breaking: `ChoiceSheet` drops `style`. Its rows lie flat on the sheet, and a check marks the
  selected one. `ChoiceOptions` drops `bundle`, and `ChoiceRow.indent` is a whole number of steps.
- Design system, breaking: `FormRow` and `SettingsGroupHeader` drop `divided`. Form rows and settings rows have
  no lines between them.
- Design system, breaking: `ValueButton` drops `outline`. Value buttons, row buttons, and text fields are filled
  instead of outlined, one step up from the page or the sheet they lie on.
- Design system: settings rows are 60 dp tall with a 16 sp title, their icons are 22 dp, and section titles are
  20 sp. Form rows are 54 dp tall with 14 sp labels, and text fields are 56 dp tall.
- Design system: the toggle switch is 50 by 30 dp, and the top corners of sheets and dialogs are 26 dp.
- Design system: sheets keep their content 20 dp from the sides, in line with the text of a page.
- Calendar range: a drag that scrolls the calendar ends on the day under the finger, also when a week scrolled in
  during the last frame.
