<<<<<<< HEAD
package com.rexomi.tv.presentation.latestmovies

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.LocalTmdbViewModel
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.filters.ContentFilterButton
import com.rexomi.tv.presentation.filters.ContentFilters
import com.rexomi.tv.presentation.filters.ContentFiltersSaver
import com.rexomi.tv.presentation.filters.filterCatalogItems
import com.rexomi.tv.presentation.viewmodel.HomeData
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel
import com.rexomi.tv.presentation.viewmodel.UiState

@Composable
fun LatestMoviesScreen(onNavigate: (String) -> Unit, onError: ScreenErrorHandler = { _, _, _ -> }) {
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    val homeState by tmdbViewModel.homeState.collectAsStateWithLifecycle()
    val trendingMovies by tmdbViewModel.trendingMovies.collectAsStateWithLifecycle()
    val popularMovies by tmdbViewModel.popularMovies.collectAsStateWithLifecycle()
    val movieGenres by tmdbViewModel.genres.collectAsStateWithLifecycle()
    val homeData = (homeState as? UiState.Success<HomeData>)?.data
    val homeError = homeState as? UiState.Error
    val operationError by tmdbViewModel.operationError.collectAsStateWithLifecycle()
    LaunchedEffect(homeError?.message) {
        homeError?.let { error ->
            onError(error.message, error.isNetworkError) { tmdbViewModel.loadHomeData() }
        }
    }
    LaunchedEffect(operationError?.message) {
        operationError?.let { error ->
            onError(error.message, error.isNetworkError) {
                tmdbViewModel.loadHomeData()
                tmdbViewModel.loadGenres()
            }
        }
    }
    var filters by rememberSaveable(stateSaver = ContentFiltersSaver) {
        mutableStateOf(ContentFilters(type = "Movies"))
    }
    val firstMovie = remember { FocusRequester() }
    val filterFocus = remember { FocusRequester() }
    val groups = linkedMapOf(
        "Featured" to listOfNotNull(homeData?.featuredMovie),
        "Top Rated" to homeData?.topRatedMovies.orEmpty(),
        "Trending" to trendingMovies,
        "Popular" to popularMovies,
        "Latest" to homeData?.latestMovies.orEmpty(),
        "Upcoming" to homeData?.upcomingMovies.orEmpty(),
    )
    val allMovies = groups.values.flatten().distinctBy(MediaItem::id)
    val categoriesById = remember(groups) {
        buildMap<String, Set<String>> {
            groups.forEach { (category, items) ->
                items.forEach { item -> put(item.id, get(item.id).orEmpty() + category) }
            }
        }
    }
    val genreNamesById = movieGenres.toMap()
    val genres = allMovies.flatMap { item ->
        item.genres + item.genreIds.mapNotNull(genreNamesById::get)
    }.distinct().sorted()
    val filteredMovies = filterCatalogItems(allMovies, filters, categoriesById)
    val loading = homeState is UiState.Loading && allMovies.isEmpty()

    BrowseFrame(
        selectedTab = "Movies",
        onNavigate = onNavigate,
        compactHeader = true,
        contentEntryFocusRequester = filterFocus,
    ) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().focusGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text("Movies", color = RexomiColors.Text)
                ContentFilterButton(
                    filters = filters,
                    genres = genres,
                    categories = groups.keys.toList(),
                    showType = false,
                    clearFilters = ContentFilters(type = "Movies"),
                    onApply = { filters = it.copy(type = "Movies") },
                    focusRequester = filterFocus,
                    modifier = Modifier.focusProperties {
                        up = headerFocusRequester ?: FocusRequester.Cancel
                    },
                )
            }
            Text("${filteredMovies.size} movies", color = RexomiColors.Primary)
            if (filteredMovies.isEmpty() && !loading) {
                Text("No movies match these filters.", color = RexomiColors.Primary)
            } else {
                PosterRail(
                    title = if (filters.category == "All") "Movies" else filters.category,
                    mediaItems = filteredMovies,
                    isLoading = loading,
                    posterHeight = 112.dp,
                    selectedFirst = true,
                    firstItemFocusRequester = firstMovie,
                ) { index ->
                    filteredMovies.getOrNull(index)?.let { item ->
                        onNavigate("${ScreenRoutes.MovieDetails}?id=${item.id}")
                    }
                }
            }
            if (filters.category == "All") {
                groups.forEach { (category, items) ->
                    val visible = filterCatalogItems(items.distinctBy(MediaItem::id), filters.copy(category = "All"))
                    if (visible.isNotEmpty()) {
                        PosterRail(category, mediaItems = visible, posterHeight = 112.dp) { index ->
                            visible.getOrNull(index)?.let { item ->
                                onNavigate("${ScreenRoutes.MovieDetails}?id=${item.id}")
                            }
                        }
                    }
                }
            }
            if (loading) Spacer(Modifier.height(1.dp))
        }
    }
}
=======
package com.rexomi.tv.presentation.latestmovies

import androidx.compose.runtime.Composable
import com.rexomi.tv.core.common.ScreenPlaceholder

@Composable
fun LatestMoviesScreen() {
    ScreenPlaceholder("Latest Movies Screen")
}
>>>>>>> origin/master
