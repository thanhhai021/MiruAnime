# Publishing an Extension Repository

MiruAnime accepts either a direct HTTPS index URL or a GitHub repository page URL. For GitHub URLs it resolves the repository's default branch to `index.json` on `raw.githubusercontent.com`.

## Important: repository visibility

The Android app currently fetches indexes without GitHub authentication. The GitHub repository hosting an index must therefore be **public**. A private repository commonly appears as HTTP 404 to unauthenticated clients, even when the URL is valid.

Do not put access tokens in an index URL or plugin manifest. Private repository authentication will require a separate secure account-authentication feature.

## Index file

Place `index.json` in the repository root. Its schema is documented in [EXTENSION_SPEC.md](EXTENSION_SPEC.md). An empty `extensions` array is valid and useful while setting up a repository.

## Example

`https://github.com/OWNER/REPOSITORY`

resolves to:

`https://raw.githubusercontent.com/OWNER/REPOSITORY/main/index.json`

The branch is discovered from GitHub's public repository metadata where available; if that lookup is unavailable, the current implementation falls back to `main`.
