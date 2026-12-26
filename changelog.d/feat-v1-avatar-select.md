- Design system: `EntryTaps.onSelect`, what a tap or a hold on a row's avatar does while the rest of
  the row opens or previews. Screen readers get it as the action "Select".
- Design system, breaking: `CompactContentRow` takes its `taps` as one `EntryTaps`, as `ContactEntry`
  does, instead of `onClick` and `onLongClick`.
- Design system: `Modifier.dragToSelect` follows the finger only after a hold that toggled its row, so
  a drag after a hold that opened a preview selects nothing.
- Design system: `EntryTokens.avatarSideWidth`, how far that side of a row reaches.
