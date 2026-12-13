package com.rexomi.tv.data.remote.model

import com.google.gson.annotations.SerializedName

data class TmdbResponse<T>(
    @field:SerializedName("page") val page: Int? = null,
    @field:SerializedName("results") val results: List<T>? = null,
    @field:SerializedName("total_pages") val totalPages: Int? = null,
    @field:SerializedName("total_results") val totalResults: Int? = null
)

data class TmdbGenreDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("name") val name: String
)

data class TmdbGenreResponse(
    @field:SerializedName("genres") val genres: List<TmdbGenreDto>? = null
)

data class TmdbCastDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("name") val name: String,
    @field:SerializedName("character") val character: String? = null,
    @field:SerializedName("profile_path") val profilePath: String? = null
)

data class TmdbCreditsResponse(
    @field:SerializedName("cast") val cast: List<TmdbCastDto>? = null
)

data class TmdbEpisodeDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("episode_number") val episodeNumber: Int,
    @field:SerializedName("name") val name: String,
    @field:SerializedName("overview") val overview: String? = null,
    @field:SerializedName("runtime") val runtime: Int? = null,
    @field:SerializedName("still_path") val stillPath: String? = null
)

data class TmdbSeasonDetailsDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("season_number") val seasonNumber: Int,
    @field:SerializedName("name") val name: String? = null,
    @field:SerializedName("episodes") val episodes: List<TmdbEpisodeDto>? = null
)
