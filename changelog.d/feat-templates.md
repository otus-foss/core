- Storage: `StringMapStore.commit` writes like `write`, but says whether the values reached the
  store, such as false when the device's storage is full.
- Design system: `RichText.insert` puts HTML at the cursor in its own paragraph after a written
  line, and one undo takes it out.
- Design system: `PreviewRow` for a row group, and `SettingRow`'s `fadesDescription`, show the
  start of something saved on one fading line.
- Design system: `InputSheet` takes `confirmIcon` and `beforeConfirm`, and `SheetFrame` takes
  `beforeDone`, so a save that fails keeps the sheet open. `InputField`'s note line now slides open
  and closed, and `InputNote.announced` has screen readers read it.
