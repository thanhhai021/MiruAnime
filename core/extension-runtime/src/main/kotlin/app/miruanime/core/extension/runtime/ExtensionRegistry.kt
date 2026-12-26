package app.miruanime.core.extension.runtime

import app.miruanime.core.extension.api.AnimeProvider

/** Resolves installed providers without coupling features to individual source implementations. */
class ExtensionRegistry {
    private val providers = linkedMapOf<String, AnimeProvider>()
    private val disabledProviderIds = mutableSetOf<String>()

    fun register(provider: AnimeProvider): Result<Unit> {
        val id = provider.descriptor.id
        if (id.isBlank()) return Result.failure(IllegalArgumentException("Provider id is required."))
        if (providers.containsKey(id)) {
            return Result.failure(IllegalStateException("Provider is already registered: $id"))
        }
        providers[id] = provider
        return Result.success(Unit)
    }

    fun unregister(providerId: String): Boolean {
        disabledProviderIds.remove(providerId)
        return providers.remove(providerId) != null
    }

    fun setEnabled(providerId: String, enabled: Boolean): Boolean {
        if (providerId !in providers) return false
        if (enabled) disabledProviderIds.remove(providerId) else disabledProviderIds.add(providerId)
        return true
    }

    fun enabledProviders(): List<AnimeProvider> =
        providers.filterKeys { it !in disabledProviderIds }.values.toList()

    fun find(providerId: String): AnimeProvider? =
        providers[providerId]?.takeUnless { providerId in disabledProviderIds }
}
