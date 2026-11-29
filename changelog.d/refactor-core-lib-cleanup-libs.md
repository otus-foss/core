- Breaking: jscontact drops `Card.localized` and `JsContactPatch`, which no app called.
  `Card.localizations` still reads and writes the PatchObjects. See docs/removed-apis.md.
- Breaking: jscontact drops the registry constants that only their own test read:
  `RelationType` except `Colleague` and `Friend`, `GrammaticalGender.Animate`, `Common`,
  `Inanimate`, and `Masculine`, `PhoneticSystem.Jyut` and `Piny`, `NameComponentKind.Separator`,
  `CardKind.Location`, `Device`, and `Application`, and `AddressComponentKind.Direction` and
  `Landmark`. Every value still decodes and encodes; write `RelationType("spouse")` instead.
- Breaking: `ContactCardFilter` keeps only `inAddressBook`, `uid`, and `email`, the conditions
  the apps send. See docs/removed-apis.md.
- jmap: add `JmapRequestBuilder.getFound`, which reads the objects a query finds with a `/get`
  in the same request.
- json-types: add `Instant.toUtcDateSeconds()`, a UTCDate without the fraction of a second.
- Breaking: jmap drops `JmapSort.collation`, `SetError.existingId`, and the `ids` parameter of
  `PushSubscriptionGetMethod`, which no app used. See docs/removed-apis.md.
- Storage: add `InMemoryStringMapStore`, an open `StringMapStore` in memory for previews and tests.
- Avatar: `HttpAvatarImageLoader` is `AutoCloseable`, so `use {}` closes it.
- Avatar: add `JmapConnection.contactPhoto`, which downloads a contact photo's blob as the
  avatar lookup does. Breaking: `DomainIconSource` is gone and `HttpWebsiteIconSource` is internal.
- Breaking: accounts drops `AccountsState.cancelHost`; call `cancelConnect`.
- Breaking: settings drops `dateFormatExample`, which only the Appearance page used.
