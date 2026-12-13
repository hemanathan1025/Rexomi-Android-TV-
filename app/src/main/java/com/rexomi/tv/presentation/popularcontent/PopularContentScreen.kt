<<<<<<< HEAD
package com.rexomi.tv.presentation.popularcontent

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
fun PopularContentScreen(onNavigate: (String) -> Unit, onError: ScreenErrorHandler = { _, _, _ -> }) {
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    val homeState by tmdbViewModel.homeState.collectAsStateWithLifecycle()
    val popularTv by tmdbViewModel.popularTv.collectAsStateWithLifecycle()
    val tvGenres by tmdbViewModel.tvGenres.collectAsStateWithLifecycle()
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
                tmdbViewModel.loadTvGenres()
            }
        }
    }
    var filters by rememberSaveable(stateSaver = ContentFiltersSaver) {
        mutableStateOf(ContentFilters(type = "Shows"))
    }
    val firstShow = remember { FocusRequester() }
    val filterFocus = remember { FocusRequester() }
    val groups = linkedMapOf(
        "Popular" to (popularTv + homeData?.popularTvShows.orEmpty()).distinctBy(MediaItem::id),
        "On the Air" to homeData?.ongoingShows.orEmpty(),
        "Airing Today" to homeData?.airingTodayShows.orEmpty(),
    )
    val allShows = groups.values.flatten().distinctBy(MediaItem::id)
    val categoriesById = remember(groups) {
        buildMap<String, Set<String>> {
            groups.forEach { (category, items) ->
                items.forEach { item -> put(item.id, get(item.id).orEmpty() + category) }
            }
        }
    }
    val genreNamesById = tvGenres.toMap()
    val genres = allShows.flatMap { item ->
        item.genres + item.genreIds.mapNotNull(genreNamesById::get)
    }.distinct().sorted()
    val filteredShows = filterCatalogItems(allShows, filters, categoriesById)
    val loading = homeState is UiState.Loading && allShows.isEmpty()

    BrowseFrame(
        selectedTab = "Shows",
        onNavigate = onNavigate,
        compactHeader = true,
        contentEntryFocusRequester = filterFocus,
    ) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().focusGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text("Shows", color = RexomiColors.Text)
                ContentFilterButton(
                    filters = filters,
                    genres = genres,
                    categories = groups.keys.toList(),
                    showType = false,
                    clearFilters = ContentFilters(type = "Shows"),
                    onApply = { filters = it.copy(type = "Shows") },
                    focusRequester = filterFocus,
                    modifier = Modifier.focusProperties {
                        up = headerFocusRequester ?: FocusRequester.Cancel
                    },
                )
            }
            Text("${filteredShows.size} shows", color = RexomiColors.Primary)
            if (filteredShows.isEmpty() && !loading) {
                Text("No shows match these filters.", color = RexomiColors.Primary)
            } else {
                PosterRail(
                    title = if (filters.category == "All") "Shows" else filters.category,
                    mediaItems = filteredShows,
                    isLoading = loading,
                    posterHeight = 112.dp,
                    selectedFirst = true,
                    firstItemFocusRequester = firstShow,
                ) { index ->
                    filteredShows.getOrNull(index)?.let { item ->
                        onNavigate("${ScreenRoutes.TVDetails}?id=${item.id}")
                    }
                }
            }
            if (filters.category == "All") {
                groups.forEach { (category, items) ->
                    val visible = filterCatalogItems(items, filters.copy(category = "All"))
                    if (visible.isNotEmpty()) {
                        PosterRail(category, mediaItems = visible, posterHeight = 112.dp) { index ->
                            visible.getOrNull(index)?.let { item ->
                                onNavigate("${ScreenRoutes.TVDetails}?id=${item.id}")
                            }
                        }
                    }
                }
            }
        }
    }
}
=======
package com.rexomi.tv.presentation.popularcontent

import androidx.compose.runtime.Composable
import com.rexomi.tv.core.common.ScreenPlaceholder

@Composable
fun PopularContentScreen() {
    ScreenPlaceholder("Popular Content Screen")
}
>>>>>>> origin/master
