package com.rexomi.tv.presentation.mylist

<<<<<<< HEAD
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
import com.rexomi.tv.core.navigation.LocalTmdbViewModel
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
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    val appContext = LocalContext.current.applicationContext
    val profileName = RexomiProfiles.activeProfile.name
    val savedKeys = RexomiProfiles.savedKeys()
    var resolvedLegacyItems by remember(profileName) { mutableStateOf<Map<String, MediaItem>>(emptyMap()) }
    LaunchedEffect(profileName, savedKeys) {
        val resolved = buildMap {
            savedKeys.forEach { key ->
                if (RexomiProfiles.savedMediaItem(key, profileName) == null) {
                    val title = RexomiProfiles.savedTitle(key, profileName)
                    val type = RexomiProfiles.savedType(key, profileName)
                    tmdbViewModel.resolveSavedMediaItem(title, type)?.let { item ->
                        RexomiProfiles.cacheSavedMediaItem(appContext, profileName, key, item)
                        put(key, item)
                    }
                }
            }
        }
        resolvedLegacyItems = resolved
    }
    val visibleKeys = savedKeys.filter { key ->
        selectedCategory == "All" || RexomiProfiles.savedType(key) == selectedCategory
    }
    val visibleItems = visibleKeys.mapNotNull { key ->
        RexomiProfiles.savedMediaItem(key, profileName) ?: resolvedLegacyItems[key]
    }
    BrowseFrame(selectedTab = "My List", onNavigate = onNavigate, contentEntryFocusRequester = firstFilter) { headerFocusRequester ->
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Text("My List", color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("${RexomiProfiles.activeProfile.name}  •  ${visibleKeys.size} titles", color = RexomiColors.Primary, fontSize = 12.sp)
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
            if (visibleKeys.isEmpty()) {
                val emptyMessage = if (savedKeys.isEmpty()) {
                    "Your list is empty. Add a movie or show to save it here."
                } else {
                    "No saved ${selectedCategory.lowercase()} yet."
                }
                Text(emptyMessage, color = RexomiColors.Primary, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                StaticPill("Browse movies", onClick = { onNavigate(ScreenRoutes.LatestMovies) })
            } else if (visibleItems.isEmpty()) {
                Text("Saved title details are unavailable. Reconnect and reopen My List to try again.", color = RexomiColors.Primary)
            } else {
                PosterRail(
                    "Saved for later",
                    itemTitles = visibleItems.map(MediaItem::title),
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
=======
import androidx.compose.runtime.Composable
import com.rexomi.tv.core.common.ScreenPlaceholder

@Composable
fun MyListScreen() {
    ScreenPlaceholder("My List Screen")
>>>>>>> origin/master
}


