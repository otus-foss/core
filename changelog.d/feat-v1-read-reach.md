- Design system: `MailDock`, the card right above a mail's action bar with everything there is to do with
  the mail. It opens upward, sinks behind the bar by its `fold`, and keeps toasts above it.
  `MailItemPart` is what a `MailItem` opens above itself.
- Design system: breaking: `MailCard`, `GrownCard`, `InviteCard`, `ThreadCard`, and `AttachmentCard` are
  gone, and so are `ReadTokens.itemMargin`, `grownRoom`, `textGapUnderWords`, and `textGapUnderCard`. See
  docs/removed-apis.md.
- Design system: breaking: `InviteItem` takes the `day` it opens, and whether it is `open`.
- Design system: an upward drag pulls a part of a `MailDock` open with the finger. Pass the card a
  `DockPull` from `rememberDockPull`, and name the part with `Modifier.pullsOpen`, `MailWord.pulls`, or
  `attachmentWord`'s `pulls`. `DockSlot` swaps what stands in one place on the card. `MotionCurve.Linear`
  is the curve of what a finger drives.
- Design system: `MailWords` sets the words in cells of equal width, each a tap and swipe target, two by
  two where there are four.
- Design system: breaking: `MailWord.short` is now `shorter`, the forms of the label that can stand in a
  narrower cell, longest first.
- Design system: `ThreadList` and `AttachmentRows`, the messages and the files that a word opens in a
  `MailDock`.
- Design system: `HtmlScroll.atEnd` tells whether an HTML mail is scrolled to its end.
- Design system: `BarFade` takes `lift`, how far up it reaches from the bar.
- Design system: `Collapsible` takes `from`, the edge its content opens from.
- Design system: toasts move with the bar they stand on, instead of following after it, and ease over only
  when another bar takes its place.
- Design system: `Motion.tween` takes `after`, the speed of the tween it waits for.
- Design system: `ChoiceSheet` takes an optional `info`, an `InfoTip` at the start of its header.
- Design system: the sheet of an `InfoTip` scrolls when its text is taller than the screen.
- Design system: `Modifier.topHairline` is public, and draws over its element's content, wholly inside it.
- Design system: `CompactContentRow` gives the first line the whole width when `CompactRowText.trailing`
  is empty.
- Design system: the icon of a `RowLine` stands on the middle of the capitals beside it, on both lines of a
  `CompactContentRow`.
- Design system: an open invitation's time, place, and calendar line up with the hour labels of its day.
- Design system: fixed: a sheet page that closes, such as an `InfoTip`'s, fades out instead of vanishing
  and leaving the sheet blank. Its `onDismiss` or done action now runs after the fade, as a sheet's runs
  after it slides away.
- Design system: `ZoomablePages` shows the pages of a `ZoomPages` to scroll, pinch, and double tap, for a
  PDF or a picture open in the app.
- Models: verify signed updates and limit downloads to the expected file size.
