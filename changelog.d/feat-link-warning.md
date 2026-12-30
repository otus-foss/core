- Design system: **breaking:** `HtmlView`'s `onOpenLink` gets an `HtmlLink`, the address with the text
  the link shows, instead of the address alone. Read `HtmlLink.url` where only the address matters.
- Design system: `HtmlView`'s `onHoldLink`, for a held web link.
- Design system: `LinkSheet`, `LinkWarningSheet`, and `LinkAddress`, which show where a link goes.
- Avatars: `PublicSuffixDomainResolver.site` and `WebSite`, the registrable domain of any web
  address's host, private names included.
