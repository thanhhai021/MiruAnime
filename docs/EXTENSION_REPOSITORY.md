# Publishing an Extension Repository

MiruAnime accepts either a direct HTTPS index URL or a GitHub repository page URL. A GitHub repository URL is currently resolved to the root `index.json` on the `main` branch:

`https://github.com/OWNER/REPOSITORY`

becomes:

`https://raw.githubusercontent.com/OWNER/REPOSITORY/main/index.json`

For repositories whose default branch is not `main`, enter the direct raw URL with the correct branch instead.

## Important: repository visibility

The Android app currently fetches indexes without GitHub authentication. The GitHub repository hosting an index must therefore be **public**. A private repository commonly appears as HTTP 404 to unauthenticated clients, even when the URL is valid.

The current `thanhhai021/MiruAnime` repository is private. It can be used for source development, but it cannot serve as an unauthenticated public extension feed. Do not put access tokens in an index URL or plugin manifest. Private repository authentication will require a separate secure account-authentication feature.

## Index file

Place `index.json` in the repository root. Its schema is documented in [EXTENSION_SPEC.md](EXTENSION_SPEC.md). An empty `extensions` array is valid while setting up a repository.
