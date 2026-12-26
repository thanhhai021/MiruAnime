package app.miruanime.core.extension.runtime

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class VerifiedExtensionManifest(
    val id: String,
    val name: String,
    val version: String,
    val apiVersion: Int,
    val language: String,
    val baseUrl: String,
    val rawJson: String,
    val sha256: String
)

/**
 * Downloads and verifies a provider manifest. This does not execute plugin code
 * or grant the provider access to Android APIs.
 */
class ExtensionPackageInstaller(
    private val client: RepositoryIndexClient = RepositoryIndexClient()
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = false }

    fun downloadAndVerify(entry: ExtensionCatalogEntry): Result<VerifiedExtensionManifest> =
        runCatching {
            val raw = client.fetch(entry.manifestUrl).getOrThrow()
            val bytes = raw.toByteArray(Charsets.UTF_8)
            require(RepositoryIndexClient.verifySha256(bytes, entry.sha256)) {
                "Manifest SHA-256 verification failed."
            }

            val root = json.parseToJsonElement(raw).jsonObject
            fun required(key: String) = root[key]?.jsonPrimitive?.content
                ?: error("Manifest is missing '$key'.")

            val schemaVersion = required("schemaVersion").toIntOrNull()
                ?: error("Manifest schemaVersion is invalid.")
            require(schemaVersion == 1) { "Unsupported manifest schema version: $schemaVersion" }

            val id = required("id")
            val name = required("name")
            val version = required("version")
            val apiVersion = required("apiVersion").toIntOrNull()
                ?: error("Manifest apiVersion is invalid.")
            val language = required("language")
            val baseUrl = required("baseUrl")

            require(id == entry.id) { "Manifest id does not match repository index." }
            require(name == entry.name) { "Manifest name does not match repository index." }
            require(version == entry.version) { "Manifest version does not match repository index." }
            require(apiVersion == entry.apiVersion) { "Manifest API version does not match repository index." }
            require(language == entry.language) { "Manifest language does not match repository index." }
            require(runCatching {
                val uri = java.net.URI(baseUrl)
                uri.scheme.equals("https", true) && !uri.host.isNullOrBlank()
            }.getOrDefault(false)) { "Manifest baseUrl must use HTTPS." }

            VerifiedExtensionManifest(
                id = id,
                name = name,
                version = version,
                apiVersion = apiVersion,
                language = language,
                baseUrl = baseUrl,
                rawJson = raw,
                sha256 = entry.sha256.lowercase()
            )
        }
}
