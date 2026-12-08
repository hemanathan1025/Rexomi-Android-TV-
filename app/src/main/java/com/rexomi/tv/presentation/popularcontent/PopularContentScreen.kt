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
fun PopularContentScreen(onNavigate: (String) -> Unit) {
    var filters by rememberSaveable(stateSaver = ContentFiltersSaver) {
        mutableStateOf(ContentFilters(type = "Shows"))
    }
    val firstShow = remember { FocusRequester() }
    val shows = RexomiSampleCatalog.filter { it.type == "Shows" }
    val genres = shows.map { it.genre }.distinct()
    val categories = shows.flatMap { it.categories }.distinct()
    val filteredShows = filterCatalogItems(shows, filters)

    BrowseFrame(selectedTab = "Shows", onNavigate = onNavigate, compactHeader = true, contentEntryFocusRequester = firstShow) { headerFocusRequester ->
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
                    categories = categories,
                    showType = false,
                    clearFilters = ContentFilters(type = "Shows"),
                    onApply = { filters = it },
                )
            }
            Text("${filteredShows.size} shows", color = RexomiColors.Primary)
            PosterRail(
                title = if (filters.category == "All") "All Shows" else "${filters.category} Shows",
                itemTitles = filteredShows.map { it.title },
                posterHeight = 82.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstShow,
                firstItemUpFocusRequester = headerFocusRequester,
            ) { onNavigate(ScreenRoutes.TVDetails) }
            if (filters.category == "All") {
                listOf("Featured", "Popular", "Trending", "Latest").forEach { collection ->
                    val titles = filterCatalogItems(shows, filters.copy(category = collection)).map { it.title }
                    if (titles.isNotEmpty()) {
                        PosterRail("$collection Shows", itemTitles = titles, posterHeight = 82.dp) {
                            onNavigate(ScreenRoutes.TVDetails)
                        }
                    }
                }
            }
        }
    }
}
