- Design system: `MailDock`, the card right above a mail's action bar with everything there is to do with
  the mail. It opens upward, sinks behind the bar by its `fold`, and keeps toasts above it.
  `MailItemPart` is what a `MailItem` opens above itself.
- Design system: breaking: `MailCard`, `GrownCard`, `InviteCard`, `ThreadCard`, and `AttachmentCard` are
  gone, and so are `ReadTokens.itemMargin`, `grownRoom`, `textGapUnderWords`, and `textGapUnderCard`. See
  docs/removed-apis.md.
- Design system: breaking: `InviteItem` takes the `day` it opens, and whether it is `open`.
- Design system: `ThreadList` and `AttachmentRows`, the messages and the files that a word opens in a
  `MailDock`.
- Design system: `HtmlScroll.atEnd` tells whether an HTML mail is scrolled to its end.
- Design system: `BarFade` takes `lift`, how far up it reaches from the bar.
- Design system: `Collapsible` takes `from`, the edge its content opens from.
- Design system: toasts move with the bar they stand on, instead of following after it, and ease over only
  when another bar takes its place.
- Design system: `Motion.tween` takes `after`, the speed of the tween it waits for.
- Models: verify signed updates and limit downloads to the expected file size.
