- Design system: a mailbox tile has no fill until it is the current page, and a tile wider than one column is a
  `SidebarEntry` with a count badge.
- Design system: `SidebarFolderEntry` folds its subfolders with an arrow at its end. Its icon no longer is a button.
- Design system: `PinnedTile` is what a tile of `SidebarTileEditor` shows, and `RemovePinButton` is the minus on it. The
  editor has no panel behind its tiles.
- Design system, breaking: `SidebarCardEntry` is gone. Use `SidebarEntry` with a `CountBadge` at its end.
- Design system, breaking: `SidebarDivider` is gone. Leave a gap between groups of rows.
