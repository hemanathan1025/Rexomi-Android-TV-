package com.rexomi.tv.presentation.popularcontent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

@Composable
fun PopularContentScreen(onNavigate: (String) -> Unit) {
    val tmdbViewModel: TmdbViewModel = viewModel()
    val popularTv by tmdbViewModel.popularTv.collectAsStateWithLifecycle()

    val firstShow = remember { FocusRequester() }

    BrowseFrame(selectedTab = "Shows", onNavigate = onNavigate, contentEntryFocusRequester = firstShow) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Shows", color = RexomiColors.Text)
            PosterRail(
                title = "Popular TV Shows",
                mediaItems = popularTv.ifEmpty { null },
                posterHeight = 82.dp,
                selectedFirst = true,
                firstItemFocusRequester = firstShow,
                firstItemUpFocusRequester = headerFocusRequester,
            ) { index ->
                val item = popularTv.getOrNull(index)
                val route = if (item != null) "${ScreenRoutes.TVDetails}?id=${item.id}" else ScreenRoutes.TVDetails
                onNavigate(route)
            }
        }
    }
}
