package com.rexomi.tv.data.remote.api

import com.rexomi.tv.data.remote.model.TmdbCreditsResponse
import com.rexomi.tv.data.remote.model.TmdbGenreResponse
import com.rexomi.tv.data.remote.model.TmdbMovieDetailsDto
import com.rexomi.tv.data.remote.model.TmdbMovieDto
import com.rexomi.tv.data.remote.model.TmdbResponse
import com.rexomi.tv.data.remote.model.TmdbSeasonDetailsDto
import com.rexomi.tv.data.remote.model.TmdbTvDetailsDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {
    @GET("trending/movie/{time_window}")
    suspend fun getTrendingMovies(
        @Path("time_window") timeWindow: String = "day"
    ): TmdbResponse<TmdbMovieDto>

    @GET("trending/tv/{time_window}")
    suspend fun getTrendingTv(
        @Path("time_window") timeWindow: String = "day"
    ): TmdbResponse<TmdbMovieDto>

    @GET("movie/popular")
    suspend fun getPopularMovies(): TmdbResponse<TmdbMovieDto>

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(): TmdbResponse<TmdbMovieDto>

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(): TmdbResponse<TmdbMovieDto>

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(): TmdbResponse<TmdbMovieDto>

    @GET("tv/popular")
    suspend fun getPopularTv(): TmdbResponse<TmdbMovieDto>

    @GET("tv/on_the_air")
    suspend fun getOnTheAirTv(): TmdbResponse<TmdbMovieDto>

    @GET("tv/airing_today")
    suspend fun getAiringTodayTv(): TmdbResponse<TmdbMovieDto>


    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int
    ): TmdbMovieDetailsDto

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int
    ): TmdbCreditsResponse

    @GET("movie/{movie_id}/recommendations")
    suspend fun getMovieRecommendations(
        @Path("movie_id") movieId: Int
    ): TmdbResponse<TmdbMovieDto>

    @GET("tv/{series_id}")
    suspend fun getTvDetails(
        @Path("series_id") seriesId: Int
    ): TmdbTvDetailsDto

    @GET("tv/{series_id}/credits")
    suspend fun getTvCredits(
        @Path("series_id") seriesId: Int
    ): TmdbCreditsResponse

    @GET("tv/{series_id}/recommendations")
    suspend fun getTvRecommendations(
        @Path("series_id") seriesId: Int
    ): TmdbResponse<TmdbMovieDto>

    @GET("tv/{series_id}/season/{season_number}")
    suspend fun getTvSeasonDetails(
        @Path("series_id") seriesId: Int,
        @Path("season_number") seasonNumber: Int
    ): TmdbSeasonDetailsDto

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String
    ): TmdbResponse<TmdbMovieDto>

    @GET("genre/movie/list")
    suspend fun getMovieGenres(): TmdbGenreResponse

    @GET("genre/tv/list")
    suspend fun getTvGenres(): TmdbGenreResponse

    @GET("discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("with_genres") genreId: Int
    ): TmdbResponse<TmdbMovieDto>

    @GET("discover/tv")
    suspend fun discoverTvByGenre(
        @Query("with_genres") genreId: Int
    ): TmdbResponse<TmdbMovieDto>
}
