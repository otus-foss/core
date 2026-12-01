- Design system: `HtmlView` takes `localImages: LocalImages?`, which shows remote images from the
  device under an `otus-image:` scheme with every network load blocked, and draws distinct
  placeholders for images still downloading and images whose download failed. `LocalImages`,
  `LocalImageState`, and `LocalImage` in `mail.read.html` describe them; only JPEG, PNG, GIF,
  WebP, and AVIF images are served.
- Design system: `shownImageAddresses(html, quote)` gives the remote image addresses of the page
  `HtmlView` shows, from the same scan, to key `LocalImages.states` by.
- Design system: `HtmlView` is a common composable instead of an `expect` one; its signature
  is unchanged apart from the new parameter.
- Design system: the HTML scanner ends a tag name at whitespace, `/`, or `>`, as browsers do.
- Design system: `ReadTokens.placeholderGap` and `placeholderTextSize` for the new placeholders.
- Design system: `ToastState.dismiss(group)` lets a group's toast leave, such as when its screen closes.
