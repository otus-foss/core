# 0027. Release model weights independently

Accepted on 2026-12-28. This revises the distribution rules in
[decision 0026](0026-date-model.md). Its privacy and accuracy requirements still apply.

The adjacent ML repository owns training, synthetic data generators, benchmarks and exports.
Core verifies signed catalogs and limits download sizes. Mail owns the date interpreter,
the opt-in switch, file storage and the initial model digest. App builds need no ML checkout.

Mail can pin a P-256 public key in an app release. Until then it makes no catalog requests.
When enabled on an unmetered network, it can accept a newer compatible version from a
signed, unexpired catalog. The catalog names a digest and byte count. Core derives the
download URL from the model ID and version. Mail checks the digest and parses the weights
before switching. On restart it verifies the saved signature. Expiry only blocks new downloads.

A rollback publishes the earlier bytes under a higher version. A new key or incompatible
runtime needs an app update. Turning off the feature removes the model and receipt.
No mail or account data goes to the release host.
