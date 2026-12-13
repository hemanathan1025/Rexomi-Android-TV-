package com.rexomi.tv.presentation.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.components.controls.TvPosterCard
import com.rexomi.tv.components.controls.TvSectionTitle
import com.rexomi.tv.core.navigation.LocalTmdbViewModel
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.filters.ContentFilterButton
import com.rexomi.tv.presentation.filters.ContentFilters
import com.rexomi.tv.presentation.filters.ContentFiltersSaver
import com.rexomi.tv.presentation.filters.filterCatalogItems
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

private val keyboardRows = listOf(
    listOf("A", "B", "C", "D", "E", "F", "G"),
    listOf("H", "I", "J", "K", "L", "M", "N"),
    listOf("O", "P", "Q", "R", "S", "T", "U"),
    listOf("V", "W", "X", "Y", "Z", "0", "1"),
    listOf("2", "3", "4", "5", "6", "7", "8", "9"),
)

@Composable
fun SearchScreen(
    onNavigate: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onError: ScreenErrorHandler = { _, _, _ -> },
) {
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    var query by rememberSaveable { mutableStateOf("") }
    var filters by rememberSaveable(stateSaver = ContentFiltersSaver) {
        mutableStateOf(ContentFilters())
    }
    val searchResults by tmdbViewModel.searchResults.collectAsStateWithLifecycle()
    val searchError by tmdbViewModel.searchError.collectAsStateWithLifecycle()
    val homeState by tmdbViewModel.homeState.collectAsStateWithLifecycle()
    val popularMovies by tmdbViewModel.popularMovies.collectAsStateWithLifecycle()
    val popularTv by tmdbViewModel.popularTv.collectAsStateWithLifecycle()
    val movieGenres by tmdbViewModel.genres.collectAsStateWithLifecycle()
    val tvGenres by tmdbViewModel.tvGenres.collectAsStateWithLifecycle()
    val allItems = remember(query, searchResults, popularMovies, popularTv) {
        (if (query.isBlank()) popularMovies + popularTv else searchResults).distinctBy { "${it.mediaType}:${it.id}" }
    }
    val categoriesById = remember(allItems, query) {
        if (query.isBlank()) allItems.associate { it.id to setOf("Popular") } else emptyMap()
    }
    val filteredItems = filterCatalogItems(allItems, filters, categoriesById)
        .filter { query.isBlank() || it.title.contains(query.trim(), ignoreCase = true) }
    val movieGenreNames = movieGenres.toMap()
    val tvGenreNames = tvGenres.toMap()
    val genres = allItems.flatMap { item ->
        val names = if (item.mediaType == "Shows") tvGenreNames else movieGenreNames
        item.genres + item.genreIds.mapNotNull(names::get)
    }.distinct().sorted()
    val firstKey = remember { FocusRequester() }
    val filterFocus = remember { FocusRequester() }
    val firstPoster = remember { FocusRequester() }
    val clearSearchFocus = remember { FocusRequester() }

    LaunchedEffect(query) {
        if (query.isNotBlank()) delay(300)
        tmdbViewModel.search(query)
    }
    LaunchedEffect(searchError) {
        searchError?.let { error ->
            onError(error.message, error.isNetworkError) { tmdbViewModel.search(query) }
        }
    }
    LaunchedEffect(homeState) {
        val error = homeState as? com.rexomi.tv.presentation.viewmodel.UiState.Error
        error?.let {
            onError(it.message, it.isNetworkError) { tmdbViewModel.loadHomeData() }
        }
    }
    BackHandler(onBack = onBack)
    BrowseFrame(selectedTab = "Search", onNavigate = onNavigate, compactHeader = true, contentEntryFocusRequester = firstKey) { headerFocusRequester ->
        Column(Modifier.fillMaxSize()) {
            Text("Search", color = RexomiColors.Text, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                SearchKeyboardPanel(
                    query = query,
                    onQueryChanged = { query = it },
                    firstKey = firstKey,
                    filterFocus = filterFocus,
                    headerFocus = headerFocusRequester,
                    modifier = Modifier.weight(1.1f).fillMaxHeight(),
                )
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Results", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        ContentFilterButton(
                            filters = filters,
                            genres = genres,
                            categories = listOf("Popular"),
                            showType = true,
                            clearFilters = ContentFilters(),
                            onApply = { filters = it },
                            focusRequester = filterFocus,
                            modifier = Modifier.focusProperties {
                                up = headerFocusRequester ?: FocusRequester.Cancel
                                down = if (filteredItems.isEmpty()) clearSearchFocus else firstPoster
                            },
                        )
                    }
                    TvSectionTitle(if (query.isBlank()) "Popular Results" else "Search Results")
                    Text("${filteredItems.size} results", color = RexomiColors.Primary, fontSize = 14.sp)
                    if (filteredItems.isEmpty()) {
                        Text(
                            if (query.isBlank()) "No popular results are available." else "No results found for \"$query\"",
                            color = RexomiColors.Text,
                            fontSize = 20.sp,
                        )
                        TvActionButton(
                            "Clear Search",
                            focusRequester = clearSearchFocus,
                            onClick = {
                                query = ""
                                filters = ContentFilters()
                                firstKey.requestFocus()
                            },
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(
                                items = filteredItems,
                                key = { item -> "${item.mediaType}:${item.id}" },
                            ) { item ->
                                TvPosterCard(
                                    title = item.title,
                                    posterUrl = item.posterUrl,
                                    posterHeight = 126.dp,
                                    focusRequester = if (item == filteredItems.firstOrNull()) firstPoster else null,
                                ) {
                                    val route = if (item.mediaType == "Shows") ScreenRoutes.TVDetails else ScreenRoutes.MovieDetails
                                    onNavigate("$route?id=${item.id}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchKeyboardPanel(
    query: String,
    onQueryChanged: (String) -> Unit,
    firstKey: FocusRequester,
    filterFocus: FocusRequester,
    headerFocus: FocusRequester?,
    modifier: Modifier,
) {
    val keyFocusRequesters = remember(firstKey) {
        keyboardRows.mapIndexed { rowIndex, row ->
            row.mapIndexed { keyIndex, _ ->
                if (rowIndex == 0 && keyIndex == 0) firstKey else FocusRequester()
            }
        }
    }
    val actionFocusRequesters = remember { List(3) { FocusRequester() } }

    Column(modifier.verticalScroll(rememberScrollState())) {
        Text(
            text = if (query.isBlank()) "Search movies and shows...  │" else "$query│",
            modifier = Modifier.fillMaxWidth().background(RexomiColors.Surface1, RoundedCornerShape(10.dp)).padding(16.dp),
            color = RexomiColors.Text,
            fontSize = 20.sp,
        )
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.fillMaxWidth().background(RexomiColors.Surface1, RoundedCornerShape(16.dp)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            keyboardRows.forEachIndexed { rowIndex, keys ->
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    keys.forEachIndexed { keyIndex, key ->
                        val keyFocus = keyFocusRequesters[rowIndex][keyIndex]
                        val previousRowIndex = (rowIndex - 1).coerceAtLeast(0)
                        TvChoice(
                            key,
                            false,
                            modifier = Modifier.focusProperties {
                                if (keyIndex > 0) left = keyFocusRequesters[rowIndex][keyIndex - 1]
                                if (keyIndex < keys.lastIndex) right = keyFocusRequesters[rowIndex][keyIndex + 1]
                                if (rowIndex > 0) {
                                    up = keyFocusRequesters[previousRowIndex][keyIndex.coerceAtMost(keyboardRows[previousRowIndex].lastIndex)]
                                } else {
                                    up = headerFocus ?: FocusRequester.Cancel
                                }
                                down = if (rowIndex == keyboardRows.lastIndex) {
                                    val actionIndex = (keyIndex * actionFocusRequesters.size / keys.size)
                                        .coerceAtMost(actionFocusRequesters.lastIndex)
                                    actionFocusRequesters[actionIndex]
                                } else {
                                    keyFocusRequesters[rowIndex + 1][keyIndex.coerceAtMost(keyboardRows[rowIndex + 1].lastIndex)]
                                }
                            },
                            focusRequester = keyFocus,
                        ) { onQueryChanged(query + key) }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvActionButton(
                    "Space",
                    modifier = Modifier.focusProperties {
                        right = actionFocusRequesters[1]
                        up = keyFocusRequesters.last()[keyFocusRequesters.last().lastIndex / 3]
                        down = filterFocus
                    },
                    focusRequester = actionFocusRequesters[0],
                ) { onQueryChanged(query + " ") }
                TvActionButton(
                    "Backspace",
                    modifier = Modifier.focusProperties {
                        left = actionFocusRequesters[0]
                        right = actionFocusRequesters[2]
                        up = keyFocusRequesters.last()[keyFocusRequesters.last().lastIndex / 2]
                        down = filterFocus
                    },
                    focusRequester = actionFocusRequesters[1],
                ) { onQueryChanged(query.dropLast(1)) }
                TvActionButton(
                    "Clear",
                    modifier = Modifier.focusProperties {
                        left = actionFocusRequesters[1]
                        up = keyFocusRequesters.last().last()
                        down = filterFocus
                    },
                    focusRequester = actionFocusRequesters[2],
                ) { onQueryChanged("") }
            }
        }
    }
}
