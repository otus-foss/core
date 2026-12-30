- Design system: `MailItem` takes `whole`, for an item such as a code or a day. Its button goes under
  the words where both do not fit side by side, as on a narrow screen or at a large text size, and
  its title and detail each take a second row before they fade out.
- Design system: a `MailItem` keeps room over and under its words at a large text size.
- Design system: `MailItem` takes `quiet`, for something that is over, such as an expired code: the
  symbol and title draw in `text3`.
- Design system: a `MailItem` changes in place. Its height eases to where it belongs. A press on its
  button runs only the action it began on, and an action that took another's place takes no tap for
  the time of a double tap, so tapping Copy twice no longer runs the Delete that took its place.
- Design system: `CompactRowText.trailingLeads` draws the trailing date in `text1`, also on a read
  row, for a list ordered by that date.
- Design system: `SwipeActions` returns a row to rest when its action takes itself away, such as
  Archive on a list that keeps filed mail.
- Inbox rows: a leading date or a quick use takes a line of its own where it would leave the text
  beside it only a letter or two, such as a long date or a code at 200% text.
- Inbox rows: a date such as "29 Jan" at the end or the start of a row stays day first in a
  right-to-left layout.
- Design system: `GroupRow` takes `valueTint`, a dot of that color before the value. A value that does
  not fit beside the label goes under it, onto a second line when it needs one, so large text no
  longer breaks words or cuts a time.
- Design system: `Sizes.colorDot`, the dot of a color before the name it belongs to in a line of text.
- Design system: a text that fades out reads the way its own first letters do, so a Hebrew one shows
  its start and fades at the left, and it is right from its first frame. A last line in one script
  fades at its own end, such as an English one under Hebrew.
- Design system: `MailboxQuickUse` and count pills grow with the text size, so large text is not cut.
- Design system: `TimeWheelPicker` offers the minute of an `initial` time that is on no five-minute
  step, such as 18:23, so confirming keeps the time it was given.
- Design system: an `InputBox`, and so an `InputField`, whose text does not fit fades on the side
  where it is hidden. It follows its cursor, which the fade never covers, and a tap leaves the text
  under the finger.
- Design system: `GroupRow` takes a null `onClick` for a row that does nothing, which is then no button.
