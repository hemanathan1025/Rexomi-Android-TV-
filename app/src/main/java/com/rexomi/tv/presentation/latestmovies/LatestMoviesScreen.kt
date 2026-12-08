package com.rexomi.tv.presentation.latestmovies

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.RexomiSampleCatalog
import com.rexomi.tv.presentation.filters.ContentFilterButton
import com.rexomi.tv.presentation.filters.ContentFilters
import com.rexomi.tv.presentation.filters.ContentFiltersSaver
import com.rexomi.tv.presentation.filters.filterCatalogItems

@Composable
fun LatestMoviesScreen(onNavigate: (String) -> Unit) {
    var filters by rememberSaveable(stateSaver = ContentFiltersSaver) {
        mutableStateOf(ContentFilters(type = "Movies", genre = "Sci-Fi"))
    }
    val firstMovie = remember { FocusRequester() }
    val movies = RexomiSampleCatalog.filter { it.type == "Movies" }
    val genres = movies.map { it.genre }.distinct()
    val categories = movies.flatMap { it.categories }.distinct()
    val filteredMovies = filterCatalogItems(movies, filters)

    BrowseFrame(selectedTab = "Movies", onNavigate = onNavigate, compactHeader = true, contentEntryFocusRequester = firstMovie) { headerFocusRequester ->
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
                    categories = categories,
                    showType = false,
                    clearFilters = ContentFilters(type = "Movies"),
                    onApply = { filters = it },
                )
            }
            Text("${filteredMovies.size} movies", color = RexomiColors.Primary)
            PosterRail(
                title = if (filters.category == "All") "All Movies" else "${filters.category} Movies",
                itemTitles = filteredMovies.map { it.title },
                posterHeight = 76.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstMovie,
                firstItemUpFocusRequester = headerFocusRequester,
            ) { onNavigate(ScreenRoutes.MovieDetails) }
            if (filters.category == "All") {
                listOf("Featured", "Popular", "Trending", "Latest").forEach { collection ->
                    val titles = filterCatalogItems(movies, filters.copy(category = collection)).map { it.title }
                    if (titles.isNotEmpty()) {
                        PosterRail("$collection Movies", itemTitles = titles, posterHeight = 76.dp) {
                            onNavigate(ScreenRoutes.MovieDetails)
                        }
                    }
                }
            }
        }
    }
}
