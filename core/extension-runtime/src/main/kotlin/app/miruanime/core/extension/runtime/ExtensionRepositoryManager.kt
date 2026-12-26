package app.miruanime.core.extension.runtime

/**
 * In-memory repository configuration manager.
 *
 * Persistence and HTTPS index fetching are intentionally separate follow-up tasks.
 */
class ExtensionRepositoryManager {
    private val repositories = linkedMapOf<String, ExtensionRepository>()

    fun all(): List<ExtensionRepository> = repositories.values.toList()

    fun add(repository: ExtensionRepository): Result<Unit> {
        if (repository.id.isBlank()) return Result.failure(IllegalArgumentException("Repository id is required."))
        if (repository.name.isBlank()) return Result.failure(IllegalArgumentException("Repository name is required."))
        if (!isHttpsUrl(repository.indexUrl)) {
            return Result.failure(IllegalArgumentException("Repository index URL must use HTTPS."))
        }
        if (repository.id in repositories) {
            return Result.failure(IllegalStateException("Repository already exists: ${repository.id}"))
        }
        repositories[repository.id] = repository
        return Result.success(Unit)
    }

    fun setEnabled(repositoryId: String, enabled: Boolean): Boolean {
        val current = repositories[repositoryId] ?: return false
        repositories[repositoryId] = current.copy(enabled = enabled)
        return true
    }

    fun remove(repositoryId: String): Boolean = repositories.remove(repositoryId) != null

    private fun isHttpsUrl(value: String): Boolean =
        runCatching { java.net.URI(value).scheme.equals("https", ignoreCase = true) &&
            !java.net.URI(value).host.isNullOrBlank()
        }.getOrDefault(false)
}
