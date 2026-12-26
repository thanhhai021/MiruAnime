# Community Extension Repositories

A repository is an HTTPS-hosted JSON index that points to versioned provider packages. Keep each provider in its own directory and publish immutable versioned releases where possible.

Before publishing a provider:
1. Confirm you have permission to access and expose the source metadata.
2. Declare only domains the provider actually needs.
3. Include a real SHA-256 digest for every package.
4. Test search, details, episode ordering, and stream extraction.
5. Document known limitations and source attribution.

The v1 contract is described in [../docs/EXTENSION_SPEC.md](../docs/EXTENSION_SPEC.md). The sample index is illustrative and is not installable until it references a real package with a valid digest.
