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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.focusRequester
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.LocalTmdbViewModel
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.GenreTile
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

@Composable
fun GenreResultsScreen(
    genreId: Int,
    genreName: String,
    onNavigate: (String) -> Unit,
    onError: ScreenErrorHandler = { _, _, _ -> },
) {
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    val movies by tmdbViewModel.genreMovies.collectAsStateWithLifecycle()
    val operationError by tmdbViewModel.operationError.collectAsStateWithLifecycle()
    val firstMovieFocus = remember { FocusRequester() }

    LaunchedEffect(genreId) {
        if (genreId > 0) tmdbViewModel.loadMoviesForGenre(genreId)
    }
    LaunchedEffect(operationError?.message) {
        operationError?.let { error ->
            onError(error.message, error.isNetworkError) {
                tmdbViewModel.loadMoviesForGenre(genreId)
            }
        }
    }
    LaunchedEffect(movies) {
        if (movies.isNotEmpty()) firstMovieFocus.requestFocus()
    }

    BrowseFrame(
        selectedTab = "Home",
        onNavigate = onNavigate,
        focusSelectedTab = false,
        contentEntryFocusRequester = firstMovieFocus,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            Text(genreName, color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            PosterRail(
                title = "$genreName Movies",
                mediaItems = movies,
                posterHeight = 150.dp,
                firstItemFocusRequester = firstMovieFocus,
                firstItemLeftFocusRequester = null,
            ) { index ->
                movies.getOrNull(index)?.let { item ->
                    onNavigate("${ScreenRoutes.MovieDetails}?id=${item.id}")
                }
            }
        }
    }
}

@Composable
fun GenresScreen(onNavigate: (String) -> Unit, onError: ScreenErrorHandler = { _, _, _ -> }) {
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    val genres by tmdbViewModel.genres.collectAsStateWithLifecycle()
    val tvGenres by tmdbViewModel.tvGenres.collectAsStateWithLifecycle()
    val genreMovies by tmdbViewModel.genreMovies.collectAsStateWithLifecycle()
    val genreShows by tmdbViewModel.genreShows.collectAsStateWithLifecycle()
    val operationError by tmdbViewModel.operationError.collectAsStateWithLifecycle()

    var selectedGenreId by remember { mutableIntStateOf(0) }
    var selectedType by rememberSaveable { mutableStateOf("Movies") }
    val activeGenres = if (selectedType == "Movies") genres else tvGenres
    val activeItems = if (selectedType == "Movies") genreMovies else genreShows

    LaunchedEffect(operationError?.message) {
        operationError?.let { error ->
            onError(error.message, error.isNetworkError) {
                when {
                    selectedGenreId == 0 && selectedType == "Movies" -> tmdbViewModel.loadGenres()
                    selectedGenreId == 0 -> tmdbViewModel.loadTvGenres()
                    selectedType == "Movies" -> tmdbViewModel.loadMoviesForGenre(selectedGenreId)
                    else -> tmdbViewModel.loadShowsForGenre(selectedGenreId)
                }
            }
        }
    }

    LaunchedEffect(selectedType, activeGenres) {
        val firstId = activeGenres.firstOrNull()?.first ?: return@LaunchedEffect
        if (selectedGenreId == 0 || activeGenres.none { it.first == selectedGenreId }) {
            selectedGenreId = firstId
            if (selectedType == "Movies") tmdbViewModel.loadMoviesForGenre(firstId)
            else tmdbViewModel.loadShowsForGenre(firstId)
        }
    }

    val activeGenreName = activeGenres.firstOrNull { it.first == selectedGenreId }?.second.orEmpty()

    BrowseFrame(selectedTab = "Home", onNavigate = onNavigate) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            Text("Browse by genre", color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Movies", "Shows").forEach { type ->
                    StaticPill(
                        text = type,
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            selectedGenreId = 0
                        },
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            activeGenres.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (id, name) ->
                        GenreTile(
                            name = name,
                            modifier = Modifier.weight(1f).padding(bottom = 2.dp),
                            selected = id == selectedGenreId,
                            onClick = {
                                selectedGenreId = id
                                if (selectedType == "Movies") tmdbViewModel.loadMoviesForGenre(id)
                                else tmdbViewModel.loadShowsForGenre(id)
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))

            if (activeGenres.isEmpty()) Text("TMDB genres are unavailable.", color = RexomiColors.Primary)
            else PosterRail(
                title = "$activeGenreName $selectedType",
                mediaItems = activeItems,
                posterHeight = 112.dp
            ) { index ->
                val item = activeItems.getOrNull(index)
                val route = if (item == null) ScreenRoutes.MovieDetails else {
                    val detailsRoute = if (selectedType == "Movies") ScreenRoutes.MovieDetails else ScreenRoutes.TVDetails
                    "$detailsRoute?id=${item.id}"
                }
                onNavigate(route)
            }
        }
    }
}
