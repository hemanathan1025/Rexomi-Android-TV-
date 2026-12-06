package com.rexomi.tv.presentation.latestmovies

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.RexomiSampleCatalog

@Composable
fun LatestMoviesScreen(onNavigate: (String) -> Unit) {
    var category by rememberSaveable { mutableStateOf("All") }
    var genre by rememberSaveable { mutableStateOf("All") }
    var sort by rememberSaveable { mutableStateOf("Popular") }
    val firstMovie = remember { FocusRequester() }
    val movies = RexomiSampleCatalog.filter { it.type == "Movies" }
    val genres = listOf("All") + movies.map { it.genre }.distinct()
    val filteredMovies = movies
        .filter { category == "All" || category in it.categories }
        .filter { genre == "All" || it.genre == genre }
        .let { if (sort == "A-Z") it.sortedBy { item -> item.title } else it }

    BrowseFrame(selectedTab = "Movies", onNavigate = onNavigate, contentEntryFocusRequester = firstMovie) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Movies", color = RexomiColors.Text)
            Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Featured", "Popular", "Trending", "Latest").forEach { option ->
                    TvChoice(option, category == option) { category = option }
                }
            }
            Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                genres.forEach { option -> TvChoice(option, genre == option) { genre = option } }
            }
            Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sort", color = RexomiColors.Primary)
                listOf("Popular", "A-Z").forEach { option -> TvChoice(option, sort == option) { sort = option } }
                Spacer(Modifier.weight(1f))
                Text("${filteredMovies.size} movies", color = RexomiColors.Primary)
            }
            PosterRail(
                title = if (category == "All") "All Movies" else "$category Movies",
                itemTitles = filteredMovies.map { it.title },
                posterHeight = 76.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstMovie,
                firstItemUpFocusRequester = headerFocusRequester,
            ) { onNavigate(ScreenRoutes.MovieDetails) }
            if (category == "All" && genre == "All") {
                listOf("Featured", "Popular", "Trending", "Latest").forEach { collection ->
                    val titles = movies.filter { collection in it.categories }.map { it.title }
                    PosterRail("$collection Movies", itemTitles = titles, posterHeight = 76.dp) {
                        onNavigate(ScreenRoutes.MovieDetails)
                    }
                }
            }
        }
    }
}
