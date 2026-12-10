package com.rexomi.tv.data.model

data class MediaItem(
    val id: String,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double,
    val releaseYear: String,
    val mediaType: String, // "Movies" or "Shows"
    val durationOrMeta: String = "",
    val genres: List<String> = emptyList(),
    val genreIds: List<Int> = emptyList()
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profileUrl: String? = null
)

data class Episode(
    val id: Int,
    val episodeNumber: Int,
    val title: String,
    val overview: String,
    val runtime: String,
    val stillUrl: String? = null
)

data class MediaDetails(
    val mediaItem: MediaItem,
    val tagline: String = "",
    val cast: List<CastMember> = emptyList(),
    val recommendations: List<MediaItem> = emptyList(),
    val seasonsCount: Int = 1,
    val episodes: List<Episode> = emptyList()
)
