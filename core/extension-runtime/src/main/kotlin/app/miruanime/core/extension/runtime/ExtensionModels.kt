package app.miruanime.core.extension.runtime

/** A user-configured source of community extension packages. */
data class ExtensionRepository(
    val id: String,
    val name: String,
    val indexUrl: String,
    val enabled: Boolean = true
)

/** An entry advertised by a repository index. */
data class ExtensionCatalogEntry(
    val id: String,
    val name: String,
    val version: String,
    val apiVersion: Int,
    val manifestUrl: String,
    val sha256: String,
    val language: String,
    val domains: Set<String>,
    val permissions: Set<ExtensionPermission>,
    val description: String = ""
)

enum class ExtensionPermission {
    NETWORK,
    WEBVIEW,
    STORAGE_CACHE
}

data class InstalledExtension(
    val id: String,
    val version: String,
    val repositoryId: String,
    val enabled: Boolean = true
)

sealed interface ManifestValidation {
    data object Valid : ManifestValidation
    data class Invalid(val reasons: List<String>) : ManifestValidation
}
