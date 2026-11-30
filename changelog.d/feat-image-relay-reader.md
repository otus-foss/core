- Design system: `HtmlView` takes `localImages: LocalImages?`, which shows remote images from the
  device under an `otus-image:` scheme with every network load blocked, and draws distinct
  placeholders for images still downloading and images whose download failed. `LocalImages`,
  `LocalImageState`, and `LocalImage` describe them.
- Design system: `HtmlView` is a common composable instead of an `expect` one; its signature
  is unchanged apart from the new parameter.
- Design system: `ReadTokens.placeholderGap` and `placeholderTextSize` for the new placeholders.
