package com.rexomi.tv.data.remote.model

import com.google.gson.annotations.SerializedName

data class TmdbTvDetailsDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("name") val name: String? = null,
    @field:SerializedName("overview") val overview: String? = null,
    @field:SerializedName("poster_path") val posterPath: String? = null,
    @field:SerializedName("backdrop_path") val backdropPath: String? = null,
    @field:SerializedName("vote_average") val voteAverage: Double? = null,
    @field:SerializedName("first_air_date") val firstAirDate: String? = null,
    @field:SerializedName("number_of_seasons") val numberOfSeasons: Int? = null,
    @field:SerializedName("genres") val genres: List<TmdbGenreDto>? = null,
    @field:SerializedName("tagline") val tagline: String? = null,
    @field:SerializedName("number_of_episodes") val numberOfEpisodes: Int? = null,
    @field:SerializedName("episode_run_time") val episodeRunTime: List<Int>? = null,
    @field:SerializedName("status") val status: String? = null,
    @field:SerializedName("original_language") val originalLanguage: String? = null,
    @field:SerializedName("last_air_date") val lastAirDate: String? = null,
    @field:SerializedName("in_production") val inProduction: Boolean? = null,
    @field:SerializedName("seasons") val seasons: List<TmdbSeasonSummaryDto>? = null,
    @field:SerializedName("networks") val networks: List<TmdbCompanyDto>? = null,
    @field:SerializedName("production_companies") val productionCompanies: List<TmdbCompanyDto>? = null,
    @field:SerializedName("origin_country") val originCountries: List<String>? = null
)

data class TmdbSeasonSummaryDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("name") val name: String? = null,
    @field:SerializedName("season_number") val seasonNumber: Int,
    @field:SerializedName("episode_count") val episodeCount: Int? = null,
    @field:SerializedName("air_date") val airDate: String? = null,
    @field:SerializedName("poster_path") val posterPath: String? = null
)

data class TmdbCompanyDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("name") val name: String
)

data class TmdbCountryDto(
    @field:SerializedName("iso_3166_1") val code: String? = null,
    @field:SerializedName("name") val name: String
)
