- Design system, breaking: `RecipientLine` drops `collapsedAfter`, and shows everyone on the line. Its new `problem`
  shows the text in the field as a red chip with the problem below it, such as "Finish this address to send".
- Design system: `FoldedRecipients` names everyone a message goes to on one line, and unfolds to the lines of people.
- Design system: chips of people are filled instead of outlined, and 40 dp tall with a 28 dp avatar.
- Design system: a primary `ActionButton` that waits sets `LocalOnSelectedFill` for its content, so an avatar shows
  on its gray.
- Design system: value buttons, text fields, and chips of people are `bgLight` in a grown panel, as on a sheet.
