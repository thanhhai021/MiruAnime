package app.miruanime.core.extension.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryIndexParserTest {
    private val parser = RepositoryIndexParser()

    @Test
    fun parsesValidIndexAndResolvesRelativeManifestUrl() {
        val json = """
            {
              "schemaVersion": 1,
              "repository": { "id": "community.test", "name": "Test Sources" },
              "extensions": [{
                "id": "test.anime.source",
                "version": "1.0.0",
                "apiVersion": "1",
                "name": "Test Anime",
                "language": "vi",
                "manifest": "extensions/test/source.json",
                "sha256": "${"a".repeat(64)}",
                "permissions": ["network"],
                "domains": ["example.org"]
              }]
            }
        """.trimIndent()

        val result = parser.parse(json, "https://repo.example/index.json").getOrThrow()
        assertEquals("community.test", result.repository.id)
        assertEquals(
            "https://repo.example/extensions/test/source.json",
            result.extensions.single().manifestUrl
        )
        assertEquals(setOf(ExtensionPermission.NETWORK), result.extensions.single().permissions)
    }

    @Test
    fun rejectsUnsupportedSchemaVersion() {
        val result = parser.parse(
            """{"schemaVersion":2,"repository":{"id":"x","name":"X"},"extensions":[]}""",
            "https://repo.example/index.json"
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun rejectsHttpRepositoryUrl() {
        val result = parser.parse(
            """{"schemaVersion":1,"repository":{"id":"x","name":"X"},"extensions":[]}""",
            "http://repo.example/index.json"
        )
        assertTrue(result.isFailure)
    }
}
