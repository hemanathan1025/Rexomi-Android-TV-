package com.rexomi.tv.presentation.popularcontent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.rexomi.tv.core.navigation.ScreenRoutes
import androidx.compose.ui.unit.dp
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail

@Composable
fun PopularContentScreen(onNavigate: (String) -> Unit) {
    val firstShow = remember { FocusRequester() }
    BrowseFrame(selectedTab = "Shows", onNavigate = onNavigate, contentEntryFocusRequester = firstShow) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PosterRail(
                "Popular TV Shows",
                posterHeight = 82.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstShow,
                firstItemUpFocusRequester = headerFocusRequester,
            ) { onNavigate(ScreenRoutes.TVDetails) }
            PosterRail("Ongoing Shows", posterHeight = 82.dp) { onNavigate(ScreenRoutes.TVDetails) }
            PosterRail("Airing Today", posterHeight = 82.dp) { onNavigate(ScreenRoutes.TVDetails) }
        }
    }
}
