# MiruAnime Architecture

## Guiding principle

The app must not know the implementation details of any anime website. UI and playback consume normalized domain models; extensions translate website-specific behavior into the stable provider contract.

## High-level flow

```text
Compose UI
   |
   v
Domain use cases ---- Library / History
   |
   +---- Catalog repository
   |        |
   |        +---- Extension provider registry
   |                  |
   |                  +---- JSON provider runtime
   |                  +---- JavaScript sandbox (planned)
   |                  +---- Built-in native providers (rare)
   |
   +---- Source resolver
              |
              +---- Provider search / detail / episodes
              +---- Episode identity matching
              +---- Stream candidates + health scoring
                         |
                         v
                 Playback coordinator
                    |           |
                 Media3      WebView
```

## Module boundaries

- **app**: composition root, navigation, application lifecycle. No website scraping.
- **core:model**: immutable normalized entities; no Android UI dependencies.
- **core:domain**: use cases and interfaces.
- **core:data**: Room and repository implementations.
- **core:extension-api**: versioned contracts exposed to providers.
- **core:extension-runtime**: manifest validation, repository indexes, install/update lifecycle, permission enforcement.
- **core:source-resolver**: concurrent source queries, normalized matching, stream ranking and fallback.
- **core:player**: Media3 session and WebView playback handoff.
- **feature modules**: presentation only; they call domain use cases.

## Provider lifecycle

1. Load repository index over HTTPS.
2. Validate index schema and package metadata.
3. Verify package integrity and compatibility.
4. Ask for explicit installation when required.
5. Store package in app-private storage.
6. Register only declared capabilities and domains.
7. Run provider calls with timeouts, cancellation, bounded response sizes, and per-domain network policy.
8. Quarantine repeated failures and expose diagnostics to the user.
9. Update only after validating the replacement package.

## Source independence

Every provider returns normalized IDs and entities. Since different websites use different IDs, cross-source matching must be explicit and confidence-scored; never assume IDs are globally interchangeable.

## Playback

A provider returns one or more stream candidates containing URL, MIME/container hints, headers, cookies policy, subtitles, and an optional referer. The playback coordinator chooses Media3 for direct HLS, DASH, and progressive media. WebView is a fallback for supported embedded-player pages, not a universal bypass for arbitrary site restrictions.

## Security

- Treat repository indexes and plugins as untrusted.
- Require HTTPS repository endpoints by default.
- Validate package hashes and signatures where available.
- Restrict provider network access to declared domains.
- Never expose arbitrary app filesystem access, Android permissions, or unrestricted reflection to scripts.
- Enforce execution timeouts, memory/response limits, and cancellation.
- Do not execute downloaded Kotlin/DEX code as a general plugin mechanism.
- Provide clear source attribution and a way to disable/remove a provider.
