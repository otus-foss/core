- Design system: `ContextLine` takes `wholeTitle`, for a title such as a code or a day, which is never
  cut while there is room under it: a detail that does not fit beside it goes under it, within the same
  height, and the button takes a row of its own rather than cut the title. On a narrow line or at a
  large text size any line's button does, so large text no longer hides a code or ends "Copy" in an
  ellipsis.
- Design system: `ContextLine` takes `quiet`, for something that is over, such as an expired code: the
  symbol and title draw in `text3`.
- Design system: a `ContextLine` changes in place. Its texts and height ease to where they belong, and a
  button that goes fades out. A press on its button runs only the action it began on, and an action
  that took another's place takes no tap for the time of a double tap, so tapping Copy twice no longer
  runs the Delete that took its place.
- Design system: `CompactRowText.marks` now show before a `quickUse`, which takes the place of only
  the folders and "+N". An app that wants no marks on such a row passes none. In a narrow row the
  text keeps a least width, then the first marks make room, then the quick use takes its own line.
- Design system: `CompactRowText.trailingLeads` draws the trailing date in `text1`, also on a read
  row, for a list ordered by that date.
- Design system: `SwipeActions` returns a row to rest when its action takes itself away, such as
  Archive on a list that keeps filed mail.
- Inbox rows: a leading date takes a line of its own where it would leave the title only a
  letter or two, such as a long date at 200% text.
- Inbox rows: a date such as "29 Jan" at the end or the start of a row stays day first in a
  right-to-left layout.
- Design system: `GroupRow` takes `valueTint`, a dot of that color before the value. A value that does
  not fit beside the label goes under it, onto a second line when it needs one, so large text no
  longer breaks words or cuts a time.
- Design system: `Sizes.colorDot`, the size of a calendar's color dot.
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
- Design system: a sheet's title stays clear of its header actions, such as beside a worded Save at a
  large text size.
- JMAP: `CalendarEvent/parse` names the calendars capability beside its own, without which Stalwart
  refuses it. A `JmapMethod` whose capability extends another overrides `using`.
