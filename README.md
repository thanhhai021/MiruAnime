# MiruAnime

An Android anime and animation streaming client built around a source-independent catalog and an extensible provider system.

## Project goals

- Add and update anime sources through user-managed repositories and plugins, without requiring an app release for compatible sources.
- Keep source extraction isolated from the catalog, playback, library, and UI layers.
- Support declarative JSON providers first, followed by sandboxed JavaScript providers.
- Use Media3 for direct media streams and a controlled WebView fallback for embedded players.
- Keep MiruAnime completely separate from MiruTime.

## Planned architecture

| Module | Responsibility |
| --- | --- |
| `:app` | Compose UI, navigation, dependency wiring |
| `:core:model` | Source-independent anime, episode, and stream models |
| `:core:domain` | Use cases and repository contracts |
| `:core:data` | Room persistence and data implementations |
| `:core:extension-api` | Stable provider SDK and capability contracts |
| `:core:extension-runtime` | Plugin loading, validation, permissions, lifecycle |
| `:core:source-resolver` | Multi-source search, episode matching, stream fallback |
| `:core:player` | Media3 playback and WebView handoff |
| `:feature:*` | Home, search, details, watch, library, settings, marketplace |

The initial Android app, extension API/runtime foundation, HTTPS repository catalog reader, and Room-backed repository list are in place. Package installation, JavaScript execution, playback, downloads, and source-specific scraping will be added incrementally.

## Extension tiers

1. **Declarative JSON** — URL templates and supported API/HTML extraction recipes.
2. **JavaScript** — sandboxed scripts for source-specific search, episode listing, and stream extraction.
3. **Native** — built-in Kotlin engines only when platform capabilities are genuinely required.

A plugin must declare its API compatibility, capabilities, domains, and permissions. Plugins are untrusted input: runtime isolation, domain restrictions, validation, and safe update handling are mandatory.

## Development

Open the project in the current stable Android Studio. The Gradle wrapper and dependency versions will be pinned as the Android build baseline is finalized.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/EXTENSION_SPEC.md](docs/EXTENSION_SPEC.md), and [docs/EXTENSION_RUNTIME.md](docs/EXTENSION_RUNTIME.md).
