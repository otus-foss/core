- Storage: `StringMapStore.commit` writes like `write`, but says whether the values reached the
  store, such as false when the device's storage is full.
- Design system: `RichText.insert` puts HTML at the cursor in its own paragraph after a written
  line, and one undo takes it out.
- Design system: `PreviewRow` for a row group, and `fadesDescription` on `SettingRow` and
  `SettingPageRow`, show the start of something saved on one fading line.
- Design system: `InputSheet` takes `confirmIcon` and `beforeConfirm`, and `SheetFrame` takes
  `beforeDone`, so a save that fails keeps the sheet open. `InputField`'s note line now slides open
  and closed, and `InputNote.announced` has screen readers read it.
- Design system: `Subpage` takes a header `action` and `scrolls = false` for content that fills the
  page. `RichTextField` is the form field for formatted text, and `RichTextBody` takes a `label`.
- Design system: `RichText.htmlWithoutImages` is the text without its images.
- Design system: a sheet page shorter than the one before it now shrinks the sheet, which used to
  keep the taller height.
- Design system: an `InputSheet` opened from another sheet now has its field focused, as one that
  opens by itself does.
- Design system: a selection in `RichTextBody` no longer goes away when the screen around it
  redraws, such as when a menu opens.
