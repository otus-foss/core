- Breaking, design system: `OptionsMenu` takes `open` and stays in the layout while closed, so it can shrink
  back into its button. Replace `if (open) OptionsMenu(items) { … }` with `OptionsMenu(items, open) { … }`.
- Design system: `OptionsMenu` grows out of its button over 240 ms, is 304 dp wide, and has 48 dp rows, or
  64 dp with a detail under the label. Menus over a dimmed app have no outline.
- Design system: the menu of a held row or element has the controls' color.
