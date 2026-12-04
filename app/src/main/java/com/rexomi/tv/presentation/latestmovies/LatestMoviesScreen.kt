package com.rexomi.tv.presentation.latestmovies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill

@Composable
fun LatestMoviesScreen(onNavigate: (String) -> Unit) {
    val firstMovie = remember { FocusRequester() }
    BrowseFrame(selectedTab = "Movies", onNavigate = onNavigate, contentEntryFocusRequester = firstMovie) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PosterRail(
                "Top Rated",
                posterHeight = 76.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstMovie,
                firstItemUpFocusRequester = headerFocusRequester,
            ) {
                onNavigate(ScreenRoutes.MovieDetails)
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Genres", color = RexomiColors.Text)
                Spacer(Modifier.weight(1f))
                StaticPill("Browse all", onClick = { onNavigate(ScreenRoutes.Genres) })
            }
            Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Action", "Comedy", "Drama", "Sci-Fi", "Horror", "Romance").forEach {
                    StaticPill(it, onClick = { onNavigate(ScreenRoutes.Genres) })
                }
            }
            PosterRail("Recommended for you", count = 8, posterHeight = 76.dp) { onNavigate(ScreenRoutes.MovieDetails) }
            PosterRail("My List", count = 8, posterHeight = 76.dp) { onNavigate(ScreenRoutes.MyList) }
        }
    }
}
