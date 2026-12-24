- Design system: the two buttons of a `ButtonPair` are equally wide, 52 dp tall, and filled. A long label takes the room
  it needs from the other button, and in right-to-left layouts the pair is mirrored.
- Design system: `ConfirmDialog` is up to 364 dp wide and dims the page once on Android, no longer twice.
- Design system, breaking: `PageTokens.dialogMaxWidth` is gone. Only `ConfirmDialog` used it, and its width is now its own.
