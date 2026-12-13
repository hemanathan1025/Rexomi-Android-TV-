package com.rexomi.tv.core.navigation

import android.net.Uri

object ScreenRoutes {
    const val Splash = "splash"
    const val ProfileSelection = "profile-selection"
    const val Profile = "profile"
    const val Home = "home"
    const val TVDetails = "tv-details"
    const val Search = "search"
    const val Player = "player"
    const val CreateProfile = "create-profile"
    const val Trending = "trending"
    const val LatestMovies = "latest-movies"
    const val PopularContent = "popular-content"
    const val MovieDetails = "movie-details"
    const val Genres = "genres"
    const val GenreResults = "genre-results"
    const val Filters = "filters"
    const val MyList = "my-list"
    const val AudioSubtitles = "audio-subtitles"
    const val Loading = "loading"
    const val EmptyResults = "empty-results"
    const val Error = "error"
    const val NoNetwork = "no-network"

    fun player(contentId: String, title: String): String =
        "$Player?contentId=${Uri.encode(contentId)}&title=${Uri.encode(title)}"

    fun genreResults(genreId: Int, genreName: String): String =
        "$GenreResults?genreId=$genreId&genreName=${Uri.encode(genreName)}"
}

typealias ScreenErrorHandler = (message: String, isNetworkError: Boolean, retry: () -> Unit) -> Unit
