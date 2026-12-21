- Storage: `StringMapStore.commit` writes like `write`, but says whether the values reached the
  store, such as false when the device's storage is full.
- Design system: `RichText.insert` puts HTML at the cursor in its own paragraph after a written
  line, and one undo takes it out.
- Design system: `PreviewRow` for a row group, and `SettingRow`'s `fadesDescription`, show the
  start of something saved on one fading line.
