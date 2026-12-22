- Design system: `InfoStrip` takes `open: UiAction?`, which a tap anywhere outside the button runs.
  Screen readers announce its label, which never shows, and an unframed strip takes no taps.
- Design system: `InfoStrip` takes `quiet`, for something that is over, such as an expired code: the
  symbol and title draw in `text3` and the subtitle in `text2`.
- Design system: an `InfoStrip` title or subtitle that does not fit fades out instead of ending in
  an ellipsis.
- Design system: `CompactRowText.marks` now show before a `quickUse`, which takes the place of only
  the folders and "+N". An app that wants no marks on such a row passes none.
- Design system: `CompactRowText.trailingLeads` draws the trailing date in `text1`, also on a read
  row, for a list ordered by that date.
- Design system: `GroupRow` takes `valueTint`, a dot of that color before the value. A value too long
  for the row fades out, and the label and chevron keep their place.
- Design system: `Sizes.colorDot`, the size of a calendar's color dot.
- Design system: a faded line that would lose its start on the right, such as a Hebrew one, keeps it
  and fades at the left.
