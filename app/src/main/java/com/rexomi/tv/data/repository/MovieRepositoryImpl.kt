package com.rexomi.tv.data.repository

import android.util.Log
import com.rexomi.tv.data.model.CastMember
import com.rexomi.tv.data.model.Episode
import com.rexomi.tv.data.model.MediaDetails
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.data.model.SeasonSummary
import com.rexomi.tv.data.remote.api.TmdbApiService
import com.rexomi.tv.data.remote.api.TmdbClient
import com.rexomi.tv.data.remote.model.TmdbMovieDetailsDto
import com.rexomi.tv.data.remote.model.TmdbMovieDto
import com.rexomi.tv.data.remote.model.TmdbTvDetailsDto
import com.rexomi.tv.domain.repository.MovieRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class MovieRepositoryImpl(
    private val apiService: TmdbApiService = TmdbClient.apiService
) : MovieRepository {

    private val TAG = "MovieRepositoryImpl"
    private val imageBaseUrl = "https://image.tmdb.org/t/p/w500"
    private val backdropBaseUrl = "https://image.tmdb.org/t/p/w780"

    override suspend fun getTrendingMovies(timeWindow: String): Result<List<MediaItem>> = runCatching {
        val response = apiService.getTrendingMovies(timeWindow)
        val list = response.results.orEmpty().map { it.toMediaItem("Movies") }
        Log.d(TAG, "getTrendingMovies count: ${list.size}")
        list
    }.onFailure { Log.e(TAG, "getTrendingMovies error: ${it.message}", it) }

    override suspend fun getTrendingTv(timeWindow: String): Result<List<MediaItem>> = runCatching {
        val response = apiService.getTrendingTv(timeWindow)
        val list = response.results.orEmpty().map { it.toMediaItem("Shows") }
        Log.d(TAG, "getTrendingTv count: ${list.size}")
        list
    }.onFailure { Log.e(TAG, "getTrendingTv error: ${it.message}", it) }

    override suspend fun getPopularMovies(): Result<List<MediaItem>> = runCatching {
        val response = apiService.getPopularMovies()
        val list = response.results.orEmpty().map { it.toMediaItem("Movies") }
        Log.d(TAG, "getPopularMovies count: ${list.size}")
        list
    }.onFailure { Log.e(TAG, "getPopularMovies error: ${it.message}", it) }

    override suspend fun getNowPlayingMovies(): Result<List<MediaItem>> = runCatching {
        val response = apiService.getNowPlayingMovies()
        response.results.orEmpty().map { it.toMediaItem("Movies") }
    }.onFailure { Log.e(TAG, "getNowPlayingMovies error: ${it.message}", it) }

    override suspend fun getTopRatedMovies(): Result<List<MediaItem>> = runCatching {
        val response = apiService.getTopRatedMovies()
        val list = response.results.orEmpty().map { it.toMediaItem("Movies") }
        Log.d(TAG, "getTopRatedMovies count: ${list.size}")
        list
    }.onFailure { Log.e(TAG, "getTopRatedMovies error: ${it.message}", it) }

    override suspend fun getUpcomingMovies(): Result<List<MediaItem>> = runCatching {
        val response = apiService.getUpcomingMovies()
        val list = response.results.orEmpty().map { it.toMediaItem("Movies") }
        Log.d(TAG, "getUpcomingMovies count: ${list.size}")
        list
    }.onFailure { Log.e(TAG, "getUpcomingMovies error: ${it.message}", it) }

    override suspend fun getPopularTv(): Result<List<MediaItem>> = runCatching {
        val response = apiService.getPopularTv()
        val list = response.results.orEmpty().map { it.toMediaItem("Shows") }
        Log.d(TAG, "getPopularTv count: ${list.size}")
        list
    }.onFailure { Log.e(TAG, "getPopularTv error: ${it.message}", it) }

    override suspend fun getOnTheAirTv(): Result<List<MediaItem>> = runCatching {
        apiService.getOnTheAirTv().results.orEmpty().map { it.toMediaItem("Shows") }
    }.onFailure { Log.e(TAG, "getOnTheAirTv error: ${it.message}", it) }

    override suspend fun getAiringTodayTv(): Result<List<MediaItem>> = runCatching {
        apiService.getAiringTodayTv().results.orEmpty().map { it.toMediaItem("Shows") }
    }.onFailure { Log.e(TAG, "getAiringTodayTv error: ${it.message}", it) }

    override suspend fun getMovieRecommendations(movieId: String): Result<List<MediaItem>> = runCatching {
        apiService.getMovieRecommendations(resolveMovieId(movieId)).results.orEmpty().map { it.toMediaItem("Movies") }
    }.onFailure { Log.e(TAG, "getMovieRecommendations error for $movieId: ${it.message}", it) }

    override suspend fun getMovieDetails(movieId: String): Result<MediaItem> = runCatching {
        val idInt = resolveMovieId(movieId)
        val details = apiService.getMovieDetails(idInt)
        details.toMediaItem()
    }.onFailure { Log.e(TAG, "getMovieDetails error for $movieId: ${it.message}", it) }

    override suspend fun getTvDetails(seriesId: String): Result<MediaItem> = runCatching {
        val idInt = resolveTvId(seriesId)
        val details = apiService.getTvDetails(idInt)
        details.toMediaItem()
    }.onFailure { Log.e(TAG, "getTvDetails error for $seriesId: ${it.message}", it) }

    override suspend fun getFullMovieDetails(movieId: String): Result<MediaDetails> = runCatching {
        val idInt = resolveMovieId(movieId)
        Log.d(TAG, "getFullMovieDetails resolving movieId '$movieId' to $idInt")
        val details = apiService.getMovieDetails(idInt)
        val credits = runCatching { apiService.getMovieCredits(idInt) }.getOrNull()
        val recs = runCatching { apiService.getMovieRecommendations(idInt) }.getOrNull()

        val item = details.toMediaItem()
        val castList = credits?.cast.orEmpty().take(10).map { c ->
            CastMember(
                id = c.id,
                name = c.name,
                character = c.character.orEmpty(),
                profileUrl = c.profilePath?.let { "$imageBaseUrl$it" }
            )
        }
        val recList = recs?.results.orEmpty().take(10).map { it.toMediaItem("Movies") }

        MediaDetails(
            mediaItem = item,
            tagline = details.tagline.orEmpty(),
            cast = castList,
            recommendations = recList,
            status = details.status.orEmpty(),
            originalLanguage = details.originalLanguage.orEmpty(),
            production = details.productionCompanies.orEmpty().map { it.name },
            countries = details.productionCountries.orEmpty().map { it.name },
            budget = details.budget ?: 0L,
            revenue = details.revenue ?: 0L
        )
    }.onFailure { Log.e(TAG, "getFullMovieDetails error for $movieId: ${it.message}", it) }

    override suspend fun getFullTvDetails(seriesId: String, seasonNumber: Int): Result<MediaDetails> = runCatching {
        val idInt = resolveTvId(seriesId)
        Log.d(TAG, "getFullTvDetails resolving seriesId '$seriesId' to $idInt")
        val details = apiService.getTvDetails(idInt)
        val (credits, recs, seasonDto) = coroutineScope {
            val creditsCall = async { runCatching { apiService.getTvCredits(idInt) }.getOrNull() }
            val recommendationsCall = async {
                runCatching { apiService.getTvRecommendations(idInt) }.getOrNull()
            }
            val seasonCall = async {
                runCatching { apiService.getTvSeasonDetails(idInt, seasonNumber) }.getOrNull()
            }
            Triple(creditsCall.await(), recommendationsCall.await(), seasonCall.await())
        }

        val item = details.toMediaItem()
        val castList = credits?.cast.orEmpty().take(10).map { c ->
            CastMember(
                id = c.id,
                name = c.name,
                character = c.character.orEmpty(),
                profileUrl = c.profilePath?.let { "$imageBaseUrl$it" }
            )
        }
        val recList = recs?.results.orEmpty().take(10).map { it.toMediaItem("Shows") }
        val epList = seasonDto?.episodes.orEmpty().map { ep ->
            Episode(
                id = ep.id,
                episodeNumber = ep.episodeNumber,
                title = ep.name,
                overview = ep.overview.orEmpty(),
                runtime = ep.runtime?.let { "$it min" }.orEmpty(),
                stillUrl = ep.stillPath?.let { "$imageBaseUrl$it" }
            )
        }

        MediaDetails(
            mediaItem = item,
            tagline = details.tagline.orEmpty(),
            cast = castList,
            recommendations = recList,
            seasonsCount = (details.numberOfSeasons ?: 1).coerceAtLeast(1),
            episodes = epList,
            status = details.status.orEmpty(),
            originalLanguage = details.originalLanguage.orEmpty(),
            lastAirDate = details.lastAirDate.orEmpty(),
            episodeCount = details.numberOfEpisodes ?: 0,
            episodeRuntime = details.episodeRunTime.orEmpty(),
            production = (details.networks.orEmpty() + details.productionCompanies.orEmpty()).distinctBy { it.id }.map { it.name },
            seasons = details.seasons.orEmpty().map { season ->
                SeasonSummary(
                    number = season.seasonNumber,
                    name = season.name.orEmpty(),
                    episodeCount = season.episodeCount ?: 0,
                    airDate = season.airDate.orEmpty()
                )
            },
            countries = details.originCountries.orEmpty()
        )
    }.onFailure { Log.e(TAG, "getFullTvDetails error for $seriesId: ${it.message}", it) }

    override suspend fun getTvSeasonEpisodes(seriesId: String, seasonNumber: Int): Result<List<Episode>> = runCatching {
        val idInt = resolveTvId(seriesId)
        val seasonDto = apiService.getTvSeasonDetails(idInt, seasonNumber)
        seasonDto.episodes.orEmpty().map { ep ->
            Episode(
                id = ep.id,
                episodeNumber = ep.episodeNumber,
                title = ep.name,
                overview = ep.overview.orEmpty(),
                runtime = ep.runtime?.let { "$it min" }.orEmpty(),
                stillUrl = ep.stillPath?.let { "$imageBaseUrl$it" }
            )
        }
    }.onFailure { Log.e(TAG, "getTvSeasonEpisodes error for $seriesId S$seasonNumber: ${it.message}", it) }

    override suspend fun searchContent(query: String): Result<List<MediaItem>> = runCatching {
        if (query.isBlank()) return@runCatching emptyList()
        val response = apiService.searchMulti(query)
        val list = response.results.orEmpty().mapNotNull { dto ->
            val type = when (dto.mediaType) {
                "movie" -> "Movies"
                "tv" -> "Shows"
                else -> return@mapNotNull null
            }
            dto.toMediaItem(type)
        }
        Log.d(TAG, "searchContent '$query' count: ${list.size}")
        list
    }.onFailure { Log.e(TAG, "searchContent error for '$query': ${it.message}", it) }

    override suspend fun getGenres(): Result<List<Pair<Int, String>>> = runCatching {
        val movieGenres = apiService.getMovieGenres().genres.orEmpty()
        movieGenres.map { it.id to it.name }
    }.onFailure { Log.e(TAG, "getGenres error: ${it.message}", it) }

    override suspend fun getTvGenres(): Result<List<Pair<Int, String>>> = runCatching {
        apiService.getTvGenres().genres.orEmpty().map { it.id to it.name }
    }.onFailure { Log.e(TAG, "getTvGenres error: ${it.message}", it) }

    override suspend fun getMoviesByGenre(genreId: Int): Result<List<MediaItem>> = runCatching {
        val response = apiService.discoverMoviesByGenre(genreId)
        response.results.orEmpty().map { it.toMediaItem("Movies") }
    }.onFailure { Log.e(TAG, "getMoviesByGenre error for genre $genreId: ${it.message}", it) }

    override suspend fun getShowsByGenre(genreId: Int): Result<List<MediaItem>> = runCatching {
        val response = apiService.discoverTvByGenre(genreId)
        response.results.orEmpty().map { it.toMediaItem("Shows") }
    }.onFailure { Log.e(TAG, "getShowsByGenre error for genre $genreId: ${it.message}", it) }

    private suspend fun resolveMovieId(input: String): Int {
        val directId = input.toIntOrNull()
        if (directId != null) return directId
        val search = apiService.searchMulti(input)
        return search.results.orEmpty().firstOrNull { it.mediaType == "movie" }?.id
            ?: throw NoSuchElementException("No TMDB movie matched the requested title")
    }

    private suspend fun resolveTvId(input: String): Int {
        val directId = input.toIntOrNull()
        if (directId != null) return directId
        val search = apiService.searchMulti(input)
        return search.results.orEmpty().firstOrNull { it.mediaType == "tv" }?.id
            ?: throw NoSuchElementException("No TMDB show matched the requested title")
    }

    private fun TmdbMovieDto.toMediaItem(type: String): MediaItem {
        val resolvedTitle = title ?: name ?: "Untitled"
        val year = (releaseDate ?: firstAirDate ?: "").take(4)
        return MediaItem(
            id = id.toString(),
            title = resolvedTitle,
            overview = overview.orEmpty(),
            posterUrl = posterPath?.let { "$imageBaseUrl$it" },
            backdropUrl = backdropPath?.let { "$backdropBaseUrl$it" },
            rating = voteAverage ?: 0.0,
            releaseYear = year,
            mediaType = type,
            genreIds = genreIds.orEmpty()
        )
    }

    private fun TmdbMovieDetailsDto.toMediaItem(): MediaItem {
        val year = (releaseDate ?: "").take(4)
        val duration = runtime?.let { "${it / 60}h ${it % 60}m" } ?: ""
        val genreNames = genres.orEmpty().map { it.name }
        return MediaItem(
            id = id.toString(),
            title = title ?: "Untitled",
            overview = overview.orEmpty(),
            posterUrl = posterPath?.let { "$imageBaseUrl$it" },
            backdropUrl = backdropPath?.let { "$backdropBaseUrl$it" },
            rating = voteAverage ?: 0.0,
            releaseYear = year,
            mediaType = "Movies",
            durationOrMeta = duration,
            genres = genreNames,
            genreIds = genres.orEmpty().map { it.id }
        )
    }

    private fun TmdbTvDetailsDto.toMediaItem(): MediaItem {
        val year = (firstAirDate ?: "").take(4)
        val seasonsStr = numberOfSeasons?.let { "$it SEASONS" } ?: ""
        val genreNames = genres.orEmpty().map { it.name }
        return MediaItem(
            id = id.toString(),
            title = name ?: "Untitled",
            overview = overview.orEmpty(),
            posterUrl = posterPath?.let { "$imageBaseUrl$it" },
            backdropUrl = backdropPath?.let { "$backdropBaseUrl$it" },
            rating = voteAverage ?: 0.0,
            releaseYear = year,
            mediaType = "Shows",
            durationOrMeta = seasonsStr,
            genres = genreNames,
            genreIds = genres.orEmpty().map { it.id }
        )
    }
}
