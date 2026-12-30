- Design system: generated avatars are all `bgLight` with `text2` initials. On `selectedFill`, such as in a selected
  chip or row, they take the page's color. `ChipAvatar.colorIndex` no longer changes how an avatar looks.
- Design system: `Chip`, `PickRow`, and `ScopeRow` set `LocalOnSelectedFill` for what is inside them while they are
  selected.
- Design system, breaking: `AvatarTokens.FILL_STEP` is gone. Remove its uses.
