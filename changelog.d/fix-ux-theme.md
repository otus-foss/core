- Design system: breaking: `ThemeChoice` loses its `accent` parameter. `CustomTheme.accent` holds
  each custom theme's accent, and `ThemeChoice.accent` reads the selected theme's: the device's,
  the custom theme's, or Otus blue on a built-in theme.
- Design system: `ThemeChoice.withAccent` on a built-in theme creates and selects a custom theme,
  as `withColor` does, so built-in themes keep Otus blue.
- Settings: the saved theme stores each custom theme's accent. An older shared accent stays only
  with the custom themes saved without one.
- Settings: "Reset to Otus" selects Otus without changing custom themes, and hides while Otus is
  selected.
- Design system: under a dark theme, `HtmlView` gives a mail with its own colors the theme's page
  color as its outermost background, so no darkened backdrop shows around the mail.
