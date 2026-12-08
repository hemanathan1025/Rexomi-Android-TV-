package com.rexomi.tv.presentation.latestmovies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

@Composable
fun LatestMoviesScreen(onNavigate: (String) -> Unit) {
    val tmdbViewModel: TmdbViewModel = viewModel()
    val popularMovies by tmdbViewModel.popularMovies.collectAsStateWithLifecycle()

    val firstMovie = remember { FocusRequester() }

    BrowseFrame(selectedTab = "Movies", onNavigate = onNavigate, contentEntryFocusRequester = firstMovie) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Movies", color = RexomiColors.Text)
            PosterRail(
                title = "Popular Movies",
                mediaItems = popularMovies.ifEmpty { null },
                posterHeight = 76.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstMovie,
                firstItemUpFocusRequester = headerFocusRequester,
            ) { index ->
                val item = popularMovies.getOrNull(index)
                val route = if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails
                onNavigate(route)
            }
        }
    }
}
