- Design system: `MailCard` and `MailItem`, the card above a mail's text for the one thing that matters
  most, `MailItemText` for text under an open item, and `GrownCard`, a card grown over the page.
- Design system: `MailWords` and `MailWord`, the row of words under the card, such as "3 files" and
  "6 messages".
- Design system: breaking: `ShipmentItem`, `InviteItem`, and `ThreadCard` replace `ShipmentLine`, the
  `InviteLine` composable, and `ThreadList`. `attachmentWord` and `AttachmentCard` replace
  `AttachmentsLine`.
- Design system: breaking: `ContextLines`, `ContextLine`, `ContextLineText`, and `GrownLine` are gone.
  See docs/removed-apis.md.
