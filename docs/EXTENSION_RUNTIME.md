# Extension Runtime Foundation

The runtime now includes repository discovery and the first verified-manifest installation flow.

## Included

- User-configured HTTPS repositories stored in Room.
- Catalog-entry validation for IDs, semantic versions, supported API versions, HTTPS manifest URLs, SHA-256 digests, languages, and declared domains.
- A strict schema-version-1 repository index parser with relative manifest URL resolution.
- A bounded HTTPS client with connection/read timeouts and a response-size limit.
- SHA-256 verification for downloaded manifest bytes.
- Manifest identity checks: ID, name, version, API version, and language must match the repository index.
- Room persistence of installed manifest JSON, source URL, digest, version, and enabled state.
- A Room 1-to-2 migration for existing installations.
- Marketplace actions to install, disable, enable, and uninstall verified manifest records.

## Important execution note

Network fetches are blocking and are called from an IO dispatcher. HTTPS is required and redirects ending on HTTP are rejected.

## Security boundary

This milestone installs metadata only. It does **not** execute JavaScript, load Kotlin classes, or grant plugins direct Android access. The sample provider is intentionally not a working scraper. A future runtime must enforce domain-scoped network access and bounded execution before any provider code can run.

## Not included yet

- Declarative search/details/episode/stream extraction recipes.
- Sandboxed JavaScript execution.
- Atomic package directory installation and rollback.
- Provider runtime wiring to the anime catalog and player.
- Automatic repository refresh and update notifications.

Catalog entries are currently held in screen state and fetched again when a repository is refreshed. Installed manifests are persisted locally.
