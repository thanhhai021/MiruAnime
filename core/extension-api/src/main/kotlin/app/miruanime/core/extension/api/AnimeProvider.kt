package app.miruanime.core.extension.api

import app.miruanime.core.model.Anime
import app.miruanime.core.model.Episode
import app.miruanime.core.model.StreamCandidate

/** Stable boundary between the app and source-specific provider implementations. */
interface AnimeProvider {
    val descriptor: ProviderDescriptor

    suspend fun search(query: String, page: Int = 1): ProviderResult<List<Anime>>

    suspend fun getAnimeDetails(animeId: String): ProviderResult<Anime>

    suspend fun getEpisodes(animeId: String): ProviderResult<List<Episode>>

    suspend fun getStreams(episodeId: String): ProviderResult<List<StreamCandidate>>
}

data class ProviderDescriptor(
    val id: String,
    val name: String,
    val version: String,
    val apiVersion: Int,
    val language: String,
    val baseUrl: String,
    val capabilities: Set<ProviderCapability>,
    val domains: Set<String>
)

enum class ProviderCapability {
    SEARCH,
    ANIME_DETAILS,
    EPISODES,
    STREAMS,
    LATEST,
    SCHEDULE,
    SUBTITLES
}

sealed interface ProviderResult<out T> {
    data class Success<T>(val value: T) : ProviderResult<T>
    data class Failure(
        val code: ProviderErrorCode,
        val message: String,
        val cause: Throwable? = null
    ) : ProviderResult<Nothing>
}

enum class ProviderErrorCode {
    NETWORK,
    PARSE,
    NOT_SUPPORTED,
    RATE_LIMITED,
    INCOMPATIBLE,
    UNKNOWN
}
