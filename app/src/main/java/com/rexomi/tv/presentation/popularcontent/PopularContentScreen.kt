package com.rexomi.tv.presentation.popularcontent

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
fun PopularContentScreen(onNavigate: (String) -> Unit) {
    var category by rememberSaveable { mutableStateOf("All") }
    var genre by rememberSaveable { mutableStateOf("All") }
    var sort by rememberSaveable { mutableStateOf("Popular") }
    val firstShow = remember { FocusRequester() }
    val shows = RexomiSampleCatalog.filter { it.type == "Shows" }
    val genres = listOf("All") + shows.map { it.genre }.distinct()
    val filteredShows = shows
        .filter { category == "All" || category in it.categories }
        .filter { genre == "All" || it.genre == genre }
        .let { if (sort == "A-Z") it.sortedBy { item -> item.title } else it }

    BrowseFrame(selectedTab = "Shows", onNavigate = onNavigate, contentEntryFocusRequester = firstShow) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Shows", color = RexomiColors.Text)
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
                Text("${filteredShows.size} shows", color = RexomiColors.Primary)
            }
            PosterRail(
                title = if (category == "All") "All Shows" else "$category Shows",
                itemTitles = filteredShows.map { it.title },
                posterHeight = 82.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstShow,
                firstItemUpFocusRequester = headerFocusRequester,
            ) { onNavigate(ScreenRoutes.TVDetails) }
            if (category == "All" && genre == "All") {
                listOf("Featured", "Popular", "Trending", "Latest").forEach { collection ->
                    val titles = shows.filter { collection in it.categories }.map { it.title }
                    PosterRail("$collection Shows", itemTitles = titles, posterHeight = 82.dp) {
                        onNavigate(ScreenRoutes.TVDetails)
                    }
                }
            }
        }
    }
}
