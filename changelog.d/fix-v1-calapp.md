- Design system: `DateRangePicker` takes a `weekStart`, the first day of its weeks. It stays Monday.
- Storage: `SealedMapStore` takes `adoptsUnsealed`. An app that sealed its stores from the start passes
  false, and building them no longer loads the key.
- Design system: `ListSheet` content that scrolls itself no longer always takes the whole height. A short
  lazy list makes a short sheet; content that fills its room, such as a date picker, is as before.
- Design system: a `ChoiceSheet` with Done restores the picked option, also when the options moved
  meanwhile. It restored the row it was on.
- Avatars: `shownName(name, address)` gives the name to show for an address, and the address when the
  name reads as another one. It came from Mail.
