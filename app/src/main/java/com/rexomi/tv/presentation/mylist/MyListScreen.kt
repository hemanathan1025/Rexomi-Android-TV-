package com.rexomi.tv.presentation.mylist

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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill

@Composable
fun MyListScreen(onNavigate: (String) -> Unit) {
    val firstFilter = remember { FocusRequester() }
    val savedTitles = RexomiProfiles.savedTitles()
    BrowseFrame(selectedTab = "My List", onNavigate = onNavigate, contentEntryFocusRequester = firstFilter) { headerFocusRequester ->
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Text("My List", color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("${RexomiProfiles.activeProfile.name}  •  ${savedTitles.size} titles", color = RexomiColors.Primary, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StaticPill(
                    "All",
                    selected = true,
                    modifier = Modifier.focusProperties { if (headerFocusRequester != null) up = headerFocusRequester },
                    focusRequester = firstFilter,
                )
                StaticPill("Movies", onClick = { onNavigate(ScreenRoutes.LatestMovies) })
                StaticPill("Shows", onClick = { onNavigate(ScreenRoutes.PopularContent) })
            }
            Spacer(Modifier.height(18.dp))
            if (savedTitles.isEmpty()) {
                Text("Your list is empty. Add a movie or show to save it here.", color = RexomiColors.Primary, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                StaticPill("Browse movies", onClick = { onNavigate(ScreenRoutes.LatestMovies) })
            } else {
                PosterRail("Saved for later", itemTitles = savedTitles, posterHeight = 150.dp, selectedFirst = true) {
                    onNavigate(ScreenRoutes.MovieDetails)
                }
            }
        }
    }
}
