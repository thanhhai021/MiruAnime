package app.miruanime.core.extension.runtime

/**
 * Performs structural and policy checks before an extension package can be installed.
 * This validator does not download, parse, or execute plugin code.
 */
class ExtensionManifestValidator(
    private val supportedApiVersions: Set<Int> = setOf(1)
) {
    fun validate(entry: ExtensionCatalogEntry): ManifestValidation {
        val errors = mutableListOf<String>()

        if (!ID_PATTERN.matches(entry.id)) errors += "Extension id must use reverse-domain notation."
        if (entry.name.isBlank()) errors += "Extension name is required."
        if (!VERSION_PATTERN.matches(entry.version)) errors += "Version must use MAJOR.MINOR.PATCH format."
        if (entry.apiVersion !in supportedApiVersions) errors += "Extension API version is not supported."
        if (!isHttpsUrl(entry.manifestUrl)) errors += "Manifest URL must use HTTPS."
        if (!SHA256_PATTERN.matches(entry.sha256)) errors += "A 64-character SHA-256 digest is required."
        if (entry.language.isBlank()) errors += "Language is required."
        if (entry.domains.isEmpty()) errors += "At least one network domain must be declared."
        if (entry.domains.any { !DOMAIN_PATTERN.matches(it) }) errors += "One or more declared domains are invalid."

        return if (errors.isEmpty()) ManifestValidation.Valid else ManifestValidation.Invalid(errors)
    }

    private fun isHttpsUrl(value: String): Boolean =
        runCatching { java.net.URI(value).scheme.equals("https", ignoreCase = true) &&
            !java.net.URI(value).host.isNullOrBlank()
        }.getOrDefault(false)

    private companion object {
        val ID_PATTERN = Regex("^[a-zA-Z0-9]+([.-][a-zA-Z0-9]+)+$")
        val VERSION_PATTERN = Regex("^\\d+\\.\\d+\\.\\d+([+-][0-9A-Za-z.-]+)?$")
        val SHA256_PATTERN = Regex("^[a-fA-F0-9]{64}$")
        val DOMAIN_PATTERN = Regex("^(?=.{1,253}$)([a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$")
    }
}
