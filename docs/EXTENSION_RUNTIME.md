# Extension Runtime Foundation

The runtime now includes the first repository-index loading layer.

## Included

- User-configured HTTPS repository records (add, list, enable/disable, remove).
- Catalog-entry validation for IDs, semantic versions, supported API versions, HTTPS manifest URLs, SHA-256 digests, languages, and declared domains.
- A provider registry that supports registration, lookup, enable/disable, and removal.
- Repository index JSON models and a strict schema-version-1 parser.
- Relative manifest URL resolution against the index URL.
- A bounded HTTPS index client with connection/read timeouts and a response-size limit.
- SHA-256 digest helper for verifying downloaded package bytes.

## Important execution note

`RepositoryIndexClient.fetch` is blocking. Call it from a background thread or an IO dispatcher, never the Android main thread. It accepts HTTPS only and rejects redirects that end on HTTP.

## Local persistence

The Android app now uses Room to persist repository records and installed-extension metadata. Repository entries can be enabled, disabled, or removed from the Marketplace screen. Catalog data is currently held in screen state and is fetched again when the user refreshes a repository.

## Not included yet

- Android UI for adding and browsing repositories.
- Room persistence.
- Full manifest JSON parsing and validation from downloaded bytes.
- Package download, digest verification wired into an installer, atomic install, and rollback.
- Sandboxed JavaScript execution and declarative extraction recipes.

The parser and client do not execute plugin code. A package must be downloaded and its bytes verified against the advertised SHA-256 before installation. Unknown permission names are ignored by this draft parser; stricter schema rules and unknown required capabilities will be handled in the next compatibility pass.
