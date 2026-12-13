package com.rexomi.tv.presentation.trending

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rexomi.tv.core.navigation.LocalTmdbViewModel
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

@Composable
fun TrendingScreen(onNavigate: (String) -> Unit, onError: ScreenErrorHandler = { _, _, _ -> }) {
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    val trendingList by tmdbViewModel.trendingMovies.collectAsStateWithLifecycle()
    val popularMovies by tmdbViewModel.popularMovies.collectAsStateWithLifecycle()
    val operationError by tmdbViewModel.operationError.collectAsStateWithLifecycle()
    var selectedPeriod by remember { mutableStateOf("Today") }

    androidx.compose.runtime.LaunchedEffect(operationError?.message) {
        operationError?.let { error ->
            onError(error.message, error.isNetworkError) {
                tmdbViewModel.loadTrendingMovies(if (selectedPeriod == "Today") "day" else "week")
            }
        }
    }

    BrowseFrame(selectedTab = "Home", onNavigate = onNavigate) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StaticPill("Today", selected = selectedPeriod == "Today") {
                    selectedPeriod = "Today"
                    tmdbViewModel.loadTrendingMovies("day")
                }
                StaticPill("This Week", selected = selectedPeriod == "This Week") {
                    selectedPeriod = "This Week"
                    tmdbViewModel.loadTrendingMovies("week")
                }
            }
            PosterRail(
                title = "Trending $selectedPeriod",
                mediaItems = trendingList.ifEmpty { null },
                posterHeight = 82.dp,
                selectedFirst = true
            ) { index ->
                val item = trendingList.getOrNull(index)
                val route = if (item != null) {
                    if (item.mediaType == "Shows") "${ScreenRoutes.TVDetails}?id=${item.id}" else "${ScreenRoutes.MovieDetails}?id=${item.id}"
                } else ScreenRoutes.MovieDetails
                onNavigate(route)
            }

            PosterRail(
                title = "Popular Movies",
                mediaItems = popularMovies.ifEmpty { null },
                posterHeight = 82.dp
            ) { index ->
                val item = popularMovies.getOrNull(index)
                val route = if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails
                onNavigate(route)
            }
        }
    }
}
