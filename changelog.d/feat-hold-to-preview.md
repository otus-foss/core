- Design system: `PreviewOverlay` and `PreviewCard`, a held row's item in a card that grows out of
  the row over the dimmed list, with a menu under it, or beside it on a wide and short screen.
- Design system: `MailPreviewHeader`, the subject, sender, and date at the top of a mail's preview.
- Design system: `HtmlView(preview = true)`, a view as tall as its page that selects no text and
  hands a downward drag at its top to the scrolling parent.
- Design system: `EntryTaps.onLongClickLabel` and `CompactContentRow(onLongClickLabel = ...)`, what
  screen readers call holding a row.
- Design system, breaking: `Modifier.dragToSelect` takes `startsAt`, which says whether holding a
  row selects it. Pass `{ true }` where every row does.
