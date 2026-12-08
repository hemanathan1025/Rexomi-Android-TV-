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
    @field:SerializedName("tagline") val tagline: String? = null
)
