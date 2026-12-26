# Extension Runtime Foundation

The initial runtime module provides the app-side contracts and in-memory management primitives.

## Included

- User-configured HTTPS repository records (add, list, enable/disable, remove).
- Catalog-entry validation for IDs, semantic versions, supported API versions, HTTPS manifest URLs, SHA-256 digests, languages, and declared domains.
- A provider registry that supports registration, lookup, enable/disable, and removal.

## Not included yet

- Fetching repository indexes over the network.
- JSON decoding and schema-version migration.
- Downloading packages, verifying their SHA-256 digest, and atomic installation.
- Room persistence.
- JavaScript execution or declarative extraction.
- Marketplace UI.

The validator only checks metadata passed to it. It does not establish package trust or make untrusted plugin code safe. Installation must verify the downloaded bytes against the declared digest before registration. JavaScript must run in a restricted sandbox; arbitrary downloaded Kotlin/DEX code will not be loaded.

## Next implementation steps

1. Add a strict JSON decoder for repository indexes and manifests.
2. Add HTTPS index refresh with timeouts, response-size limits, and cancellation.
3. Persist repositories and installed package metadata in Room.
4. Implement package download, digest verification, and rollback-safe installation.
5. Connect the runtime to the Marketplace UI.
