- Avatar: `AvatarService` keeps up to 8 MiB and 4,096 results in memory instead of 64 results.
  `AvatarCacheConfig` gains `maxBytes`, and its `maxEntries` defaults to 4,096. `FileAvatarStore` keeps
  up to 2,048 records instead of 256, still within 32 MiB, and frees a sixteenth of that when full.
