package app.miruanime.core.extension.runtime

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString

@Serializable
data class RepositoryIndexDto(
    val schemaVersion: Int,
    val repository: RepositoryInfoDto,
    val extensions: List<ExtensionEntryDto>
)

@Serializable
data class RepositoryInfoDto(
    val id: String,
    val name: String,
    val homepage: String? = null
)

@Serializable
data class ExtensionEntryDto(
    val id: String,
    val version: String,
    val apiVersion: String,
    val name: String,
    val description: String = "",
    val language: String,
    val manifest: String,
    val sha256: String,
    val permissions: Set<String> = emptySet(),
    val domains: Set<String> = emptySet()
)

data class LoadedRepositoryIndex(
    val repository: RepositoryInfoDto,
    val extensions: List<ExtensionCatalogEntry>
)

class RepositoryIndexParser {
    private val json = kotlinx.serialization.json.Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    fun parse(rawJson: String, indexUrl: String): Result<LoadedRepositoryIndex> = runCatching {
        require(isHttps(indexUrl)) { "Repository index URL must use HTTPS." }
        val dto = json.decodeFromString<RepositoryIndexDto>(rawJson)
        require(dto.schemaVersion == 1) { "Unsupported repository schema version: ${dto.schemaVersion}" }
        require(dto.repository.id.isNotBlank()) { "Repository id is required." }
        require(dto.repository.name.isNotBlank()) { "Repository name is required." }

        val base = java.net.URI(indexUrl)
        val entries = dto.extensions.map { entry ->
            val apiVersion = entry.apiVersion.toIntOrNull()
                ?: error("Invalid API version for extension ${entry.id}")
            val manifestUrl = base.resolve(entry.manifest).toString()
            val permissions = entry.permissions.mapNotNull { raw ->
                when (raw.lowercase()) {
                    "network" -> ExtensionPermission.NETWORK
                    "webview" -> ExtensionPermission.WEBVIEW
                    "storage_cache" -> ExtensionPermission.STORAGE_CACHE
                    else -> null
                }
            }.toSet()

            ExtensionCatalogEntry(
                id = entry.id,
                name = entry.name,
                version = entry.version,
                apiVersion = apiVersion,
                manifestUrl = manifestUrl,
                sha256 = entry.sha256,
                language = entry.language,
                domains = entry.domains,
                permissions = permissions,
                description = entry.description
            )
        }
        val validator = ExtensionManifestValidator()
        entries.forEach { entry ->
            when (val validation = validator.validate(entry)) {
                ManifestValidation.Valid -> Unit
                is ManifestValidation.Invalid -> error(
                    "Invalid extension ${entry.id}: ${validation.reasons.joinToString()}"
                )
            }
        }
        LoadedRepositoryIndex(dto.repository, entries)
    }

    private fun isHttps(value: String): Boolean =
        runCatching {
            val uri = java.net.URI(value)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
}
