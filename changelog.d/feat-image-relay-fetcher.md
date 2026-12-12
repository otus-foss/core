- Storage: `TextCipher.sealBytes` and `openBytes` seal bytes under a context with the same key as
  text, behind a versioned `OSB` header that `isSealedBytes` recognizes. `KeystoreTextCipher` and
  `KeychainTextCipher` seal the bytes directly, `MarkingTextCipher` marks them for tests, and a
  cipher without its own form falls back to sealing them as Base64 text under a derived context.
  Sealed bytes never open as sealed text, or the other way round.
