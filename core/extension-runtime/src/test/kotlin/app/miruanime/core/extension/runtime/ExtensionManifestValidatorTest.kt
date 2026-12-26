package app.miruanime.core.extension.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionManifestValidatorTest {
    private val validator = ExtensionManifestValidator()

    @Test
    fun acceptsValidCatalogEntry() {
        val result = validator.validate(validEntry())
        assertEquals(ManifestValidation.Valid, result)
    }

    @Test
    fun rejectsHttpManifestAndInvalidDigest() {
        val result = validator.validate(validEntry().copy(
            manifestUrl = "http://example.org/manifest.json",
            sha256 = "not-a-hash"
        ))
        assertTrue(result is ManifestValidation.Invalid)
        assertEquals(2, (result as ManifestValidation.Invalid).reasons.size)
    }

    private fun validEntry() = ExtensionCatalogEntry(
        id = "community.example.anime",
        name = "Example Anime",
        version = "1.0.0",
        apiVersion = 1,
        manifestUrl = "https://example.org/manifest.json",
        sha256 = "a".repeat(64),
        language = "vi",
        domains = setOf("example.org"),
        permissions = setOf(ExtensionPermission.NETWORK)
    )
}
