- Breaking, design system: `ControlTokens.PAIR_PRIMARY_SHARE` is gone, since both buttons of a
  `ButtonPair` are as wide. Remove any use of it.
- Design system: `ButtonPair` is two pills with a gap, 52 dp high. A long label still widens its pill.
- Design system: the card of a `PreviewOverlay` has the raised color and no outline, and an HTML mail
  with colors of its own takes that color around it.
- Design system: the addresses in `LinkSheet` and `LinkWarningSheet` lie on cards in the controls' color.
