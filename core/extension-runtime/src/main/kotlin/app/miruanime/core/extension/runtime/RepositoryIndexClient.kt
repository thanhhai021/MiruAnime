package app.miruanime.core.extension.runtime

import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest

/**
 * Small blocking HTTPS client. Call from a background dispatcher/thread, never the UI thread.
 * Responses are bounded to avoid downloading untrusted, unexpectedly large documents.
 */
class RepositoryIndexClient(
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 15_000,
    private val maxResponseBytes: Int = 1_048_576
) {
    fun fetch(indexUrl: String): Result<String> = runCatching {
        val resolvedIndexUrl = normalizeIndexUrl(indexUrl)
        val uri = URI(resolvedIndexUrl)
        require(uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()) {
            "Repository URL must use HTTPS."
        }

        val connection = (URL(resolvedIndexUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MiruAnime-ExtensionClient/1")
        }

        try {
            connection.connect()
            require(connection.url.protocol.equals("https", ignoreCase = true)) {
                "Repository redirected to a non-HTTPS URL."
            }
            val status = connection.responseCode
            require(status in 200..299) { "Repository returned HTTP $status." }

            val declaredLength = connection.getHeaderFieldLong("Content-Length", -1L)
            require(declaredLength <= maxResponseBytes) { "Repository index exceeds the size limit." }

            val bytes = connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8 * 1024)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= maxResponseBytes) { "Repository index exceeds the size limit." }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            bytes.toString(Charsets.UTF_8)
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        /**
         * Accepts a direct index URL or a GitHub repository page URL.
         * GitHub repository URLs are mapped to the root index.json on the main branch.
         */
        fun normalizeIndexUrl(input: String): String {
            val uri = URI(input.trim())
            require(uri.scheme.equals("https", ignoreCase = true)) {
                "Repository URL must use HTTPS."
            }
            require(!uri.host.isNullOrBlank()) { "Repository URL is invalid." }

            if (!uri.host.equals("github.com", ignoreCase = true)) return uri.toString()

            val parts = uri.path.trim('/').split('/').filter { it.isNotBlank() }
            require(parts.size == 2) {
                "Enter a GitHub repository URL (https://github.com/owner/repository) or a direct index.json URL."
            }
            val owner = parts[0]
            val repository = parts[1].removeSuffix(".git")
            require(owner.matches(Regex("^[A-Za-z0-9-]+$")) &&
                repository.matches(Regex("^[A-Za-z0-9_.-]+$"))) {
                "GitHub repository URL is invalid."
            }
            return "https://raw.githubusercontent.com/$owner/$repository/main/index.json"
        }

        fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256")
                .digest(bytes)
                .joinToString("") { "%02x".format(it) }

        fun verifySha256(bytes: ByteArray, expected: String): Boolean =
            expected.matches(Regex("^[a-fA-F0-9]{64}$")) &&
                sha256(bytes).equals(expected, ignoreCase = true)
    }
}
