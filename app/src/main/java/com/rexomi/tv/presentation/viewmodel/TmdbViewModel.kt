package com.rexomi.tv.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rexomi.tv.data.model.Episode
import com.rexomi.tv.data.model.MediaDetails
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.data.remote.api.MissingTmdbCredentialException
import com.rexomi.tv.data.repository.MovieRepositoryImpl
import com.rexomi.tv.domain.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import java.security.cert.CertificateException
import java.security.cert.CertPathValidatorException
import retrofit2.HttpException

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val isNetworkError: Boolean = false) : UiState<Nothing>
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
    private val _isTrendingLoading = MutableStateFlow(false)
    val isTrendingLoading: StateFlow<Boolean> = _isTrendingLoading.asStateFlow()
    private var trendingJob: Job? = null
    private var trendingRequestId = 0

    private val _popularTv = MutableStateFlow<List<MediaItem>>(emptyList())
    val popularTv: StateFlow<List<MediaItem>> = _popularTv.asStateFlow()

    private val _popularMovies = MutableStateFlow<List<MediaItem>>(emptyList())
    val popularMovies: StateFlow<List<MediaItem>> = _popularMovies.asStateFlow()

    private val _searchResults = MutableStateFlow<List<MediaItem>>(emptyList())
    val searchResults: StateFlow<List<MediaItem>> = _searchResults.asStateFlow()

    private val _searchError = MutableStateFlow<UiState.Error?>(null)
    val searchError: StateFlow<UiState.Error?> = _searchError.asStateFlow()

    private val _operationError = MutableStateFlow<UiState.Error?>(null)
    val operationError: StateFlow<UiState.Error?> = _operationError.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()
    private var searchJob: Job? = null
    private var searchRequestId = 0

    private val _genres = MutableStateFlow<List<Pair<Int, String>>>(emptyList())
    val genres: StateFlow<List<Pair<Int, String>>> = _genres.asStateFlow()

    private val _genreMovies = MutableStateFlow<List<MediaItem>>(emptyList())
    val genreMovies: StateFlow<List<MediaItem>> = _genreMovies.asStateFlow()

    private val _tvGenres = MutableStateFlow<List<Pair<Int, String>>>(emptyList())
    val tvGenres: StateFlow<List<Pair<Int, String>>> = _tvGenres.asStateFlow()

    private val _genreShows = MutableStateFlow<List<MediaItem>>(emptyList())
    val genreShows: StateFlow<List<MediaItem>> = _genreShows.asStateFlow()

    private var initialDataLoadRequested = false

    fun ensureInitialDataLoaded() {
        if (initialDataLoadRequested) return
        initialDataLoadRequested = true
        loadHomeData()
        loadGenres()
        loadTvGenres()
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
                else -> {
                    val error = homeResults.mapNotNull { it.exceptionOrNull() }.firstOrNull()
                    UiState.Error(describeTmdbFailure(error), isNetworkFailure(error))
                }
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
        trendingJob?.cancel()
        val requestId = ++trendingRequestId
        _operationError.value = null
        _isTrendingLoading.value = true
        trendingJob = viewModelScope.launch {
            try {
                repository.getTrendingMovies(timeWindow)
                    .onSuccess { if (requestId == trendingRequestId) _trendingMovies.value = it }
                    .onFailure { if (requestId == trendingRequestId) _operationError.value = uiError(it) }
            } finally {
                if (requestId == trendingRequestId) _isTrendingLoading.value = false
            }
        }
    }

    fun loadGenres() {
        viewModelScope.launch {
            _operationError.value = null
            repository.getGenres().onSuccess { list ->
                _genres.value = list
            }.onFailure { _operationError.value = uiError(it) }
        }
    }

    fun loadTvGenres() {
        viewModelScope.launch {
            _operationError.value = null
            repository.getTvGenres().onSuccess { _tvGenres.value = it }
                .onFailure { _operationError.value = uiError(it) }
        }
    }

    fun loadMoviesForGenre(genreId: Int) {
        viewModelScope.launch {
            _operationError.value = null
            repository.getMoviesByGenre(genreId).onSuccess { list ->
                _genreMovies.value = list
            }.onFailure { _operationError.value = uiError(it) }
        }
    }

    fun loadShowsForGenre(genreId: Int) {
        viewModelScope.launch {
            _operationError.value = null
            repository.getShowsByGenre(genreId).onSuccess { _genreShows.value = it }
                .onFailure { _operationError.value = uiError(it) }
        }
    }

    fun search(query: String) {
        searchJob?.cancel()
        val requestId = ++searchRequestId
        _searchError.value = null
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            val result = repository.searchContent(query)
            if (requestId == searchRequestId) {
                result.onSuccess { list ->
                    _searchResults.value = list
                }.onFailure { error ->
                    _searchResults.value = emptyList()
                    _searchError.value = UiState.Error(describeTmdbFailure(error), isNetworkFailure(error))
                }
                _isSearching.value = false
            }
        }
    }

    suspend fun getFullMovieDetails(id: String): MediaDetails? =
        repository.getFullMovieDetails(id).getOrNull()

    suspend fun getFullMovieDetailsResult(id: String): Result<MediaDetails> =
        repository.getFullMovieDetails(id)

    suspend fun getFullTvDetails(id: String, seasonNumber: Int = 1): MediaDetails? =
        repository.getFullTvDetails(id, seasonNumber).getOrNull()

    suspend fun getFullTvDetailsResult(id: String, seasonNumber: Int = 1): Result<MediaDetails> =
        repository.getFullTvDetails(id, seasonNumber)

    suspend fun getTvSeasonEpisodes(seriesId: String, seasonNumber: Int): List<Episode> =
        repository.getTvSeasonEpisodes(seriesId, seasonNumber).getOrDefault(emptyList())

    suspend fun resolveSavedMediaItem(title: String, mediaType: String): MediaItem? {
        val matches = repository.searchContent(title).getOrNull().orEmpty()
            .filter { it.mediaType == mediaType }
        return matches.firstOrNull { it.title.equals(title, ignoreCase = true) }
            ?: matches.firstOrNull()
    }

    fun describeTmdbFailure(error: Throwable?): String {
        var cause = error
        while (cause != null) {
            val current = cause
            when (current) {
                is MissingTmdbCredentialException -> return current.message
                    ?: "TMDB credential is missing. Add TMDB_READ_ACCESS_TOKEN or TMDB_API_KEY to local.properties and rebuild the app."
                is UnknownHostException -> return "Can't resolve api.themoviedb.org. Check the emulator's internet or DNS settings."
                is SocketTimeoutException -> return "TMDB took too long to respond. Check the emulator's connection and retry."
                is SSLException, is CertificateException, is CertPathValidatorException -> return "TMDB's secure connection could not be verified. Check the emulator's date and time, VPN/proxy, then retry."
                is HttpException -> return when (current.code()) {
                    401, 403 -> "TMDB rejected the configured API credential (HTTP ${current.code()})."
                    429 -> "TMDB rate limit reached. Wait briefly, then retry."
                    else -> "TMDB returned HTTP ${current.code()}. Retry in a moment."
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

    fun isNetworkFailure(error: Throwable?): Boolean {
        var cause = error
        while (cause != null) {
            if (cause is MissingTmdbCredentialException) return false
            if (cause is SSLException || cause is CertificateException || cause is CertPathValidatorException) return false
            if (cause is UnknownHostException || cause is SocketTimeoutException || cause is ConnectException) return true
            if (cause is IOException) return true
            cause = cause.cause
        }
        return false
    }

    fun uiError(error: Throwable?): UiState.Error =
        UiState.Error(describeTmdbFailure(error), isNetworkFailure(error))
}
