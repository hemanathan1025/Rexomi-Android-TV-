package com.rexomi.tv.data.remote.model

import com.google.gson.annotations.SerializedName

data class TmdbMovieDetailsDto(
    @field:SerializedName("id") val id: Int,
    @field:SerializedName("title") val title: String? = null,
    @field:SerializedName("overview") val overview: String? = null,
    @field:SerializedName("poster_path") val posterPath: String? = null,
    @field:SerializedName("backdrop_path") val backdropPath: String? = null,
    @field:SerializedName("vote_average") val voteAverage: Double? = null,
    @field:SerializedName("release_date") val releaseDate: String? = null,
    @field:SerializedName("runtime") val runtime: Int? = null,
    @field:SerializedName("genres") val genres: List<TmdbGenreDto>? = null,
    @field:SerializedName("tagline") val tagline: String? = null,
    @field:SerializedName("status") val status: String? = null,
    @field:SerializedName("original_language") val originalLanguage: String? = null,
    @field:SerializedName("budget") val budget: Long? = null,
    @field:SerializedName("revenue") val revenue: Long? = null,
    @field:SerializedName("production_countries") val productionCountries: List<TmdbCountryDto>? = null,
    @field:SerializedName("production_companies") val productionCompanies: List<TmdbCompanyDto>? = null
)
