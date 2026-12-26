package app.miruanime.core.model

/**
 * Source-independent anime identity.
 *
 * Provider IDs are scoped to a provider; they must never be treated as globally unique.
 */
data class Anime(
    val id: String,
    val providerId: String,
    val title: String,
    val alternateTitles: List<String> = emptyList(),
    val synopsis: String? = null,
    val posterUrl: String? = null,
    val genres: List<String> = emptyList()
)

data class Episode(
    val id: String,
    val providerId: String,
    val animeId: String,
    val title: String,
    val number: Double? = null,
    val url: String? = null
)

enum class StreamType {
    HLS,
    DASH,
    MP4,
    EMBED,
    UNKNOWN
}

data class SubtitleTrack(
    val language: String,
    val url: String,
    val format: String? = null,
    val label: String? = null
)

data class StreamCandidate(
    val url: String,
    val type: StreamType = StreamType.UNKNOWN,
    val quality: String? = null,
    val headers: Map<String, String> = emptyMap(),
    val referer: String? = null,
    val subtitles: List<SubtitleTrack> = emptyList()
)
