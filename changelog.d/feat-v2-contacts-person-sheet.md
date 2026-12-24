- Design system: `PersonHeading`, the avatar, name, address, and buttons at the top of a person's sheet.
- Design system: `ActionButton` takes an `icon`, is 56 dp high, and has the fill of any other
  control. It is gray while a primary button waits.
- Design system: `SheetFrame` can leave its title to its content with `showsTitle = false`. Screen readers
  still hear it.
- Design system: `MailLineRow` is public, and a `MailLine` without a preview takes one line.
- Design system: `PickerSearch` has the fill of any other control instead of an outline. Controls in a
  `Dropdown` now take the color that shows on it.
- Design system: `RowCaption`, the regular caption over a few rows, such as a person's recent mail.
