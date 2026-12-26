# Local Extension Database

MiruAnime stores user-managed extension repository configuration and installed-extension metadata in a Room database named `miruanime.db`.

## Tables

- `extension_repositories`: repository ID, display name, HTTPS index URL, enabled state, and added timestamp.
- `installed_extensions`: extension ID, name, version, source repository, enabled state, and installation timestamp.

The first schema is version 1. Future schema changes must add explicit Room migrations; do not use destructive migration in production because it would erase the user's repository and installation state.

This database stores metadata only. Downloaded extension package files and their integrity verification will be implemented separately in the installer milestone.
