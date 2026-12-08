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
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.components.controls.TvPosterCard
import com.rexomi.tv.components.controls.TvSectionTitle
import com.rexomi.tv.core.navigation.ScreenRoutes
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
fun SearchScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    val tmdbViewModel: TmdbViewModel = viewModel()
    var query by rememberSaveable { mutableStateOf("") }
    var filters by rememberSaveable(stateSaver = ContentFiltersSaver) {
        mutableStateOf(ContentFilters())
    }
    val searchResults by tmdbViewModel.searchResults.collectAsStateWithLifecycle()
    val popularMovies by tmdbViewModel.popularMovies.collectAsStateWithLifecycle()
    val popularTv by tmdbViewModel.popularTv.collectAsStateWithLifecycle()
    val allItems = remember(query, searchResults, popularMovies, popularTv) {
        (if (query.isBlank()) popularMovies + popularTv else searchResults).distinctBy { "${it.mediaType}:${it.id}" }
    }
    val categoriesById = remember(allItems, query) {
        if (query.isBlank()) allItems.associate { it.id to setOf("Popular") } else emptyMap()
    }
    val filteredItems = filterCatalogItems(allItems, filters, categoriesById)
        .filter { query.isBlank() || it.title.contains(query.trim(), ignoreCase = true) }
    val genres = allItems.flatMap(MediaItem::genres).distinct().sorted()
    val firstKey = remember { FocusRequester() }
    val filterFocus = remember { FocusRequester() }
    val firstPoster = remember { FocusRequester() }

    LaunchedEffect(query) { tmdbViewModel.search(query) }
    BackHandler(onBack = onBack)
    BrowseFrame(selectedTab = "Search", onNavigate = onNavigate, compactHeader = true, contentEntryFocusRequester = firstKey) {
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
                            modifier = Modifier.focusProperties { down = firstPoster },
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
                        TvActionButton("Clear Search", onClick = { query = ""; filters = ContentFilters() })
                    } else {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(filteredItems) { item ->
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
    modifier: Modifier,
) {
    Column(modifier.verticalScroll(rememberScrollState())) {
        Text(
            text = if (query.isBlank()) "Search movies and shows..." else query,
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
                        TvChoice(
                            key,
                            false,
                            modifier = if (rowIndex == keyboardRows.lastIndex) Modifier.focusProperties { down = filterFocus } else Modifier,
                            focusRequester = if (rowIndex == 0 && keyIndex == 0) firstKey else null,
                        ) { onQueryChanged(query + key) }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvActionButton("Space", modifier = Modifier.focusProperties { down = filterFocus }) { onQueryChanged(query + " ") }
                TvActionButton("Backspace", modifier = Modifier.focusProperties { down = filterFocus }) { onQueryChanged(query.dropLast(1)) }
                TvActionButton("Clear", modifier = Modifier.focusProperties { down = filterFocus }) { onQueryChanged("") }
            }
        }
    }
}
