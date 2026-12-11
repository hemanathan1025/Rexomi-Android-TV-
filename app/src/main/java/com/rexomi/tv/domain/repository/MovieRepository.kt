package com.rexomi.tv.domain.repository

import com.rexomi.tv.data.model.Episode
import com.rexomi.tv.data.model.MediaDetails
import com.rexomi.tv.data.model.MediaItem

interface MovieRepository {
    suspend fun getTrendingMovies(timeWindow: String = "day"): Result<List<MediaItem>>
    suspend fun getTrendingTv(timeWindow: String = "day"): Result<List<MediaItem>>
    suspend fun getPopularMovies(): Result<List<MediaItem>>
    suspend fun getNowPlayingMovies(): Result<List<MediaItem>>
    suspend fun getTopRatedMovies(): Result<List<MediaItem>>
    suspend fun getUpcomingMovies(): Result<List<MediaItem>>
    suspend fun getPopularTv(): Result<List<MediaItem>>
    suspend fun getOnTheAirTv(): Result<List<MediaItem>>
    suspend fun getAiringTodayTv(): Result<List<MediaItem>>
    suspend fun getMovieRecommendations(movieId: String): Result<List<MediaItem>>
    suspend fun getMovieDetails(movieId: String): Result<MediaItem>
    suspend fun getTvDetails(seriesId: String): Result<MediaItem>
    suspend fun getFullMovieDetails(movieId: String): Result<MediaDetails>
    suspend fun getFullTvDetails(seriesId: String, seasonNumber: Int = 1): Result<MediaDetails>
    suspend fun getTvSeasonEpisodes(seriesId: String, seasonNumber: Int): Result<List<Episode>>
    suspend fun searchContent(query: String): Result<List<MediaItem>>
    suspend fun getGenres(): Result<List<Pair<Int, String>>>
    suspend fun getTvGenres(): Result<List<Pair<Int, String>>>
    suspend fun getMoviesByGenre(genreId: Int): Result<List<MediaItem>>
    suspend fun getShowsByGenre(genreId: Int): Result<List<MediaItem>>
}
