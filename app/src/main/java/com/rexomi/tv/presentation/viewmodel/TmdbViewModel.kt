package com.rexomi.tv.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rexomi.tv.data.model.Episode
import com.rexomi.tv.data.model.MediaDetails
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.data.repository.MovieRepositoryImpl
import com.rexomi.tv.domain.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
    object Empty : UiState<Nothing>
}

data class HomeData(
    val featuredMovie: MediaItem? = null,
    val topRatedMovies: List<MediaItem> = emptyList(),
    val latestMovies: List<MediaItem> = emptyList(),
    val popularMovies: List<MediaItem> = emptyList(),
    val upcomingMovies: List<MediaItem> = emptyList(),
    val popularTvShows: List<MediaItem> = emptyList(),
    val ongoingShows: List<MediaItem> = emptyList(),
    val airingTodayShows: List<MediaItem> = emptyList(),
    val recommendations: List<MediaItem> = emptyList()
)

class TmdbViewModel(
    private val repository: MovieRepository = MovieRepositoryImpl()
) : ViewModel() {

    private val _homeState = MutableStateFlow<UiState<HomeData>>(UiState.Loading)
    val homeState: StateFlow<UiState<HomeData>> = _homeState.asStateFlow()

    private val _trendingMovies = MutableStateFlow<List<MediaItem>>(emptyList())
    val trendingMovies: StateFlow<List<MediaItem>> = _trendingMovies.asStateFlow()

    private val _popularTv = MutableStateFlow<List<MediaItem>>(emptyList())
    val popularTv: StateFlow<List<MediaItem>> = _popularTv.asStateFlow()

    private val _popularMovies = MutableStateFlow<List<MediaItem>>(emptyList())
    val popularMovies: StateFlow<List<MediaItem>> = _popularMovies.asStateFlow()

    private val _searchResults = MutableStateFlow<List<MediaItem>>(emptyList())
    val searchResults: StateFlow<List<MediaItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _genres = MutableStateFlow<List<Pair<Int, String>>>(emptyList())
    val genres: StateFlow<List<Pair<Int, String>>> = _genres.asStateFlow()

    private val _genreMovies = MutableStateFlow<List<MediaItem>>(emptyList())
    val genreMovies: StateFlow<List<MediaItem>> = _genreMovies.asStateFlow()

    init {
        loadHomeData()
        loadGenres()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _homeState.value = UiState.Loading
            val homeResults = coroutineScope {
                listOf(
                    async { repository.getTrendingMovies("day") },
                    async { repository.getTopRatedMovies() },
                    async { repository.getNowPlayingMovies() },
                    async { repository.getPopularMovies() },
                    async { repository.getUpcomingMovies() },
                    async { repository.getPopularTv() },
                ).map { it.await() }
            }
            val trendingRes = homeResults[0]
            val topRatedRes = homeResults[1]
            val latestRes = homeResults[2]
            val popularMoviesRes = homeResults[3]
            val upcomingMoviesRes = homeResults[4]
            val popularTvRes = homeResults[5]

            val featured = trendingRes.getOrNull()?.firstOrNull() ?: popularMoviesRes.getOrNull()?.firstOrNull()
            val topRated = topRatedRes.getOrDefault(emptyList())
            val popular = popularMoviesRes.getOrDefault(emptyList())
            val upcoming = upcomingMoviesRes.getOrDefault(emptyList())
            val tvShows = popularTvRes.getOrDefault(emptyList())
            val trending = trendingRes.getOrDefault(emptyList())

            _trendingMovies.value = trending
            _popularTv.value = tvShows
            _popularMovies.value = popular

            val homeData = HomeData(
                featuredMovie = featured,
                topRatedMovies = topRated,
                latestMovies = latestRes.getOrDefault(emptyList()),
                popularMovies = popular,
                upcomingMovies = upcoming,
                popularTvShows = tvShows
            )

            val anyRequestSucceeded = listOf(
                trendingRes,
                topRatedRes,
                latestRes,
                popularMoviesRes,
                upcomingMoviesRes,
                popularTvRes,
            ).any { it.isSuccess }
            val hasContent = featured != null || topRated.isNotEmpty() ||
                homeData.latestMovies.isNotEmpty() || popular.isNotEmpty() ||
                upcoming.isNotEmpty() || tvShows.isNotEmpty()
            _homeState.value = when {
                hasContent -> UiState.Success(homeData)
                anyRequestSucceeded -> UiState.Empty
                else -> UiState.Error(describeTmdbFailure(homeResults.mapNotNull { it.exceptionOrNull() }.firstOrNull()))
            }

            if (hasContent) {
                viewModelScope.launch {
                    val (ongoing, airing, recs) = coroutineScope {
                        listOf(
                            async { repository.getOnTheAirTv().getOrDefault(emptyList()) },
                            async { repository.getAiringTodayTv().getOrDefault(emptyList()) },
                            async { featured?.let { repository.getMovieRecommendations(it.id).getOrDefault(emptyList()) }.orEmpty() },
                        ).map { it.await() }
                    }
                    val current = (_homeState.value as? UiState.Success)?.data ?: return@launch
                    _homeState.value = UiState.Success(current.copy(
                        ongoingShows = ongoing,
                        airingTodayShows = airing,
                        recommendations = recs,
                    ))
                }
            }
        }
    }

    fun loadTrendingMovies(timeWindow: String) {
        viewModelScope.launch {
            repository.getTrendingMovies(timeWindow).onSuccess { _trendingMovies.value = it }
        }
    }

    fun loadGenres() {
        viewModelScope.launch {
            repository.getGenres().onSuccess { list ->
                _genres.value = list
                if (list.isNotEmpty()) {
                    loadMoviesForGenre(list.first().first)
                }
            }
        }
    }

    fun loadMoviesForGenre(genreId: Int) {
        viewModelScope.launch {
            repository.getMoviesByGenre(genreId).onSuccess { list ->
                _genreMovies.value = list
            }
        }
    }

    fun search(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            repository.searchContent(query).onSuccess { list ->
                _searchResults.value = list
            }.onFailure {
                _searchResults.value = emptyList()
            }
            _isSearching.value = false
        }
    }

    suspend fun getFullMovieDetails(id: String): MediaDetails? =
        repository.getFullMovieDetails(id).getOrNull()

    suspend fun getFullTvDetails(id: String, seasonNumber: Int = 1): MediaDetails? =
        repository.getFullTvDetails(id, seasonNumber).getOrNull()

    suspend fun getTvSeasonEpisodes(seriesId: String, seasonNumber: Int): List<Episode> =
        repository.getTvSeasonEpisodes(seriesId, seasonNumber).getOrDefault(emptyList())

    private fun describeTmdbFailure(error: Throwable?): String {
        var cause = error
        while (cause != null) {
            val current = cause
            when (current) {
                is UnknownHostException -> return "Can't resolve api.themoviedb.org. Check the emulator's internet or DNS settings."
                is SocketTimeoutException -> return "TMDB took too long to respond. Check the emulator's connection and retry."
                is HttpException -> return when (current.code()) {
                    401, 403 -> "TMDB rejected the configured API credential (HTTP ${current.code()})."
                    429 -> "TMDB rate limit reached. Wait briefly, then retry."
                    else -> "TMDB returned HTTP ${current.code()}. Retry in a moment."
                }
                is IllegalStateException -> if (current.message?.contains("credential is not configured") == true) {
                    return "TMDB credential is missing from local.properties. Add it and rebuild the app."
                }
            }
            cause = current.cause
        }
        return if (error is IOException) {
            "Couldn't connect to TMDB. Check the emulator's internet connection and retry."
        } else {
            "TMDB couldn't load Home content. Retry, and check Android Studio Logcat if it continues."
        }
    }
}
