# MiruAnime Roadmap

## Milestone 0 — Foundation
- [x] Define product goals and module boundaries.
- [x] Draft extension repository and provider contracts.
- [x] Add Android Gradle project and Gradle wrapper (local build verification remains developer-run).
- [x] Add normalized domain models and provider interfaces.

## Milestone 1 — First runnable app
- [ ] Compose app shell and navigation.
- [ ] Room database for library and watch history.
- [x] In-memory repository manager (add, list, enable, disable, remove).
- [ ] HTTPS index refresh and Room persistence.
- [x] Initial provider metadata validation and in-memory registry.
- [ ] Strict JSON decoding and schema validation.
- [ ] One test fixture provider using deterministic mock data.

## Milestone 2 — Anime discovery
- [ ] Search and latest feeds across enabled providers.
- [ ] Anime details and episode lists.
- [ ] Cross-source anime/episode matching with confidence scores.
- [ ] Provider diagnostics and failure isolation.

## Milestone 3 — Playback
- [ ] Media3 HLS/DASH/MP4 playback.
- [ ] Request headers, referer, and scoped cookies.
- [ ] WebView embed handoff with navigation/domain controls.
- [ ] Subtitle selection and synchronization.
- [ ] Resume position, history, and next-episode flow.

## Milestone 4 — Extensibility
- [ ] Sandboxed JavaScript runtime.
- [ ] Community repository publishing guide.
- [ ] Package integrity and signing strategy.
- [ ] Automatic updates with rollback and compatibility checks.

## Milestone 5 — Quality
- [ ] Offline metadata/library behavior.
- [ ] Downloads where provider and legal permissions allow.
- [ ] Android TV layout.
- [ ] Accessibility, localization, and performance testing.
