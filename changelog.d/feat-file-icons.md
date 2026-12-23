- Design system: `symbol_file_<kind>` and `symbol_file_<kind>_detailed`, a symbol for each of
  the 26 `AttachmentKind`s. `tools/symbols/glyphs/files.py` and `files_detailed.py` draw them.
- Design system: `AttachmentKind` adds Text, Data, Design, DiskImage, Email, Web, Key, Signature,
  Encrypted, App, Font, Ebook, Location, and Database.
- Design system: breaking: `FileIcon` takes an `icon: DrawableResource` and draws the kind's
  detailed symbol with the extension label, or the picture. `FileKindTokens` loses its fills and
  page shape constants and adds `LABEL_INSET`.
- Design system: `ControlTokens.chipFileOverlap` and `chipFileRing`, which overlap the files pill's
  symbols on bgDark page knockouts.
