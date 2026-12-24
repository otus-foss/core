- Design system, breaking: `AttachmentChip` is filled, and takes the file's `UploadState` and `onRetry`. A failed file
  has a red mark, and tapping it runs `onRetry` instead of opening its menu.
- Design system: `EditableImage` takes `failed`, which shows its status in the image's place.
- Design system: a selected `ResizableImage` has an accent outline and handle. The guides of a drag are solid, with
  their labels under the image.
- Design system: `FormattingBar` is as tall as the action bar, without a divider, and its `trailing` button stands
  beside the row.
- Design system: `ImageBar` shows its sizes without a track, and its ⋯ opens an `OptionsMenu`.
- Design system: `QuoteChip` is filled like the attachment chips.
- Design system, breaking: `ComposeTokens` drops `formatBarHeight`, `formatDividerHeight`, `guideDash`, and
  `quoteRadius`.
- Design system: `ContextPanelScope.fittedRow` lays chips out in the rail's width, so a long one gives way to the buttons
  beside it.
- Design system, breaking: `SignatureTokens` drops `addressLabelMaxWidth`.
