package com.rexomi.tv.presentation.genres

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.GenreTile
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

@Composable
fun GenresScreen(onNavigate: (String) -> Unit, onError: ScreenErrorHandler = { _, _, _ -> }) {
    val tmdbViewModel: TmdbViewModel = viewModel()
    val genres by tmdbViewModel.genres.collectAsStateWithLifecycle()
    val genreMovies by tmdbViewModel.genreMovies.collectAsStateWithLifecycle()
    val operationError by tmdbViewModel.operationError.collectAsStateWithLifecycle()

    var selectedGenreId by remember { mutableIntStateOf(0) }

    LaunchedEffect(operationError?.message) {
        operationError?.let { error ->
            onError(error.message, error.isNetworkError) {
                if (selectedGenreId == 0) tmdbViewModel.loadGenres()
                else tmdbViewModel.loadMoviesForGenre(selectedGenreId)
            }
        }
    }

    LaunchedEffect(genres) {
        val firstId = genres.firstOrNull()?.first ?: return@LaunchedEffect
        if (selectedGenreId == 0) {
            selectedGenreId = firstId
            tmdbViewModel.loadMoviesForGenre(firstId)
        }
    }

    val activeGenreName = genres.firstOrNull { it.first == selectedGenreId }?.second.orEmpty()

    BrowseFrame(selectedTab = "Movies", onNavigate = onNavigate) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            Text("Browse by genre", color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))

            genres.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (id, name) ->
                        GenreTile(
                            name = name,
                            modifier = Modifier.weight(1f).padding(bottom = 2.dp),
                            selected = id == selectedGenreId,
                            onClick = {
                                selectedGenreId = id
                                tmdbViewModel.loadMoviesForGenre(id)
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))

            if (genres.isEmpty()) Text("TMDB genres are unavailable.", color = RexomiColors.Primary)
            else PosterRail(
                title = "$activeGenreName Movies",
                mediaItems = genreMovies,
                posterHeight = 112.dp
            ) { index ->
                val item = genreMovies.getOrNull(index)
                val route = if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails
                onNavigate(route)
            }
        }
    }
}
