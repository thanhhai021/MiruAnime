package app.miruanime.core.extension.runtime

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryIndexClientTest {
    @Test
    fun verifiesSha256Digest() {
        val bytes = "MiruAnime extension".toByteArray()
        val digest = RepositoryIndexClient.sha256(bytes)
        assertTrue(RepositoryIndexClient.verifySha256(bytes, digest))
        assertFalse(RepositoryIndexClient.verifySha256(bytes, "0".repeat(64)))
    }

    @Test
    fun rejectsMalformedDigest() {
        assertFalse(RepositoryIndexClient.verifySha256(byteArrayOf(1, 2, 3), "invalid"))
    }
}
