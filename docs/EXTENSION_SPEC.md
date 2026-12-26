# MiruAnime Extension Contract (Draft v1)

This document defines the first compatibility boundary. It is intentionally small; changes that break installed providers require an API version change and migration plan.

## Repository index

A repository publishes an HTTPS JSON index. The index contains metadata only; each package is fetched separately.

```json
{
  "schemaVersion": 1,
  "repository": {
    "id": "community.example",
    "name": "Community Sources",
    "homepage": "https://example.org"
  },
  "extensions": [
    {
      "id": "example.anime.source",
      "version": "1.0.0",
      "apiVersion": "1",
      "name": "Example Anime",
      "description": "Example provider manifest",
      "language": "vi",
      "manifest": "extensions/example/source.json",
      "sha256": "REPLACE_WITH_REAL_SHA256",
      "permissions": ["network"],
      "domains": ["example.org", "cdn.example.org"]
    }
  ]
}
```

## Provider manifest

The initial declarative provider format describes capabilities and extraction strategy. Unsupported operations must fail with a typed error; the app must not silently guess.

```json
{
  "schemaVersion": 1,
  "id": "example.anime.source",
  "name": "Example Anime",
  "version": "1.0.0",
  "apiVersion": "1",
  "language": "vi",
  "baseUrl": "https://example.org",
  "capabilities": ["search", "anime_details", "episodes", "stream"],
  "strategy": {
    "type": "webview_or_recipe"
  }
}
```

This is a contract example, not a working scraper. A real provider must define validated extraction recipes or a supported script entry point.

## Normalized provider operations

- `search(query, page)` → paged anime results.
- `getAnimeDetails(animeId)` → title, artwork, synopsis, genres, status, and source-local ID.
- `getEpisodes(animeId)` → ordered episodes with source-local IDs.
- `getStreams(episodeId)` → ordered stream candidates.
- Optional: `getLatest(page)`, `getSchedule(date)`, `getSubtitles(streamId)`.

## Normalized stream candidate

A stream candidate may contain:

- URL and media type (HLS, DASH, MP4, or embed page).
- Required request headers and referer.
- Cookie scope, limited to the provider's declared domains.
- Subtitle tracks with language, format, and URL.
- Quality label and source-specific metadata.

Secrets, arbitrary filesystem paths, and arbitrary Android intents are not valid provider fields.

## JavaScript tier (planned)

JavaScript providers will run in a restricted runtime. They will receive only the SDK bridge and declared network capabilities. No Node APIs, filesystem, reflection, class loading, or direct Android access. Execution must be cancellable and bounded.

## Compatibility policy

- Major API changes require a new API version.
- Minor additions must be optional and safely ignored by older clients.
- Unknown required capabilities make a plugin incompatible.
- Package hashes must be checked before installation.
- Repository metadata and provider metadata must be validated before use.
