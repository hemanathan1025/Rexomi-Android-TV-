package com.rexomi.tv.presentation.mylist

import android.net.Uri
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel

@Composable
fun MyListScreen(onNavigate: (String) -> Unit) {
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    val firstFilter = remember { FocusRequester() }
    val tmdbViewModel: TmdbViewModel = viewModel()
    val appContext = LocalContext.current.applicationContext
    val profileName = RexomiProfiles.activeProfile.name
    val savedTitles = RexomiProfiles.savedTitles()
    var resolvedLegacyItems by remember(profileName) { mutableStateOf<Map<String, MediaItem>>(emptyMap()) }
    LaunchedEffect(profileName, savedTitles) {
        val resolved = buildMap {
            savedTitles.forEach { title ->
                if (RexomiProfiles.savedMediaItem(title, profileName) == null) {
                    val type = RexomiProfiles.savedType(title, profileName)
                    tmdbViewModel.resolveSavedMediaItem(title, type)?.let { item ->
                        RexomiProfiles.cacheSavedMediaItem(appContext, profileName, item)
                        put(title, item)
                    }
                }
            }
        }
        resolvedLegacyItems = resolved
    }
    val visibleTitles = savedTitles.filter { title ->
        selectedCategory == "All" || RexomiProfiles.savedType(title) == selectedCategory
    }
    val visibleItems = visibleTitles.map { title ->
        RexomiProfiles.savedMediaItem(title, profileName)
            ?: resolvedLegacyItems[title]
            ?: MediaItem(
                id = title,
                title = title,
                overview = "",
                posterUrl = null,
                backdropUrl = null,
                rating = 0.0,
                releaseYear = "",
                mediaType = RexomiProfiles.savedType(title, profileName),
            )
    }
    BrowseFrame(selectedTab = "My List", onNavigate = onNavigate, contentEntryFocusRequester = firstFilter) { headerFocusRequester ->
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Text("My List", color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("${RexomiProfiles.activeProfile.name}  •  ${visibleTitles.size} titles", color = RexomiColors.Primary, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("All", "Movies", "Shows").forEachIndexed { index, category ->
                    StaticPill(
                        category,
                        selected = selectedCategory == category,
                        modifier = if (index == 0) {
                            Modifier.focusProperties {
                                up = headerFocusRequester ?: FocusRequester.Cancel
                            }
                        } else Modifier,
                        focusRequester = if (index == 0) firstFilter else null,
                        onClick = { selectedCategory = category },
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            if (visibleTitles.isEmpty()) {
                val emptyMessage = if (savedTitles.isEmpty()) {
                    "Your list is empty. Add a movie or show to save it here."
                } else {
                    "No saved ${selectedCategory.lowercase()} yet."
                }
                Text(emptyMessage, color = RexomiColors.Primary, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                StaticPill("Browse movies", onClick = { onNavigate(ScreenRoutes.LatestMovies) })
            } else {
                PosterRail(
                    "Saved for later",
                    itemTitles = visibleTitles,
                    mediaItems = visibleItems,
                    posterHeight = 150.dp,
                    selectedFirst = true,
                ) { index ->
                    visibleItems.getOrNull(index)?.let { item ->
                        val route = if (item.mediaType == "Shows") ScreenRoutes.TVDetails else ScreenRoutes.MovieDetails
                        onNavigate("$route?id=${Uri.encode(item.id)}")
                    }
                }
            }
        }
    }
}


