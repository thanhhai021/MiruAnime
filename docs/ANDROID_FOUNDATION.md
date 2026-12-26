# Android Foundation

The first Android foundation milestone adds a minimal runnable Compose application and two Kotlin/JVM modules.

## Requirements

- Android Studio with Android SDK Platform 36 installed.
- JDK 17 (Android Studio's bundled JBR 17 is suitable).
- Gradle 8.13 distribution, as configured by the wrapper properties once the wrapper is generated.

## Modules

- `:app`: Android application and Compose entry point.
- `:core:model`: source-independent anime, episode, subtitle, and stream models.
- `:core:extension-api`: provider descriptor, capabilities, result types, and provider interface.

## Current limitations

This is a foundation skeleton, not a finished streaming client. It does not yet include a plugin interpreter, repository marketplace, scraper, Media3 player, WebView player, persistence, or download manager.

The extension API is deliberately independent of Android so it can be tested as plain Kotlin/JVM code and implemented by multiple provider runtimes.
