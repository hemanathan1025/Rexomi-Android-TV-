<<<<<<< HEAD
package com.rexomi.tv.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.rexomi.tv.core.navigation.LocalTmdbViewModel
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.navigation.ScreenErrorHandler
import com.rexomi.tv.components.controls.SpotlightLoader
import com.rexomi.tv.core.profile.PlaybackProgress
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill
import com.rexomi.tv.presentation.viewmodel.TmdbViewModel
import com.rexomi.tv.presentation.viewmodel.UiState
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    onError: ScreenErrorHandler = { _, _, _ -> },
) {
    val tmdbViewModel: TmdbViewModel = LocalTmdbViewModel.current
    LaunchedEffect(tmdbViewModel) { tmdbViewModel.ensureInitialDataLoaded() }
    val homeState by tmdbViewModel.homeState.collectAsStateWithLifecycle()
    val spotlight = rememberInfiniteTransition(label = "homeSpotlight")
    val spotlightPhase by spotlight.animateFloat(0f, 1f, infiniteRepeatable(tween(2200), RepeatMode.Restart), label = "beam")
    val isHomeLoading = homeState is UiState.Loading
    val homeData = (homeState as? UiState.Success)?.data
    val featuredItem = homeData?.featuredMovie
    val featuredContentId = featuredItem?.let { "movie:${it.id}" }
    val featuredCanContinue = featuredContentId != null &&
        RexomiProfiles.continueWatchingList().any { it.contentId == featuredContentId }
    val trendingMovies by tmdbViewModel.trendingMovies.collectAsStateWithLifecycle()
    val isTrendingLoading by tmdbViewModel.isTrendingLoading.collectAsStateWithLifecycle()
    val tmdbGenres by tmdbViewModel.genres.collectAsStateWithLifecycle()
    val homeError = homeState as? UiState.Error
    val operationError by tmdbViewModel.operationError.collectAsStateWithLifecycle()
    var selectedTrendingPeriod by remember { mutableStateOf("Today") }
    var trendingCardFocused by remember { mutableStateOf(false) }
    var restoreTrendingCardFocus by remember { mutableStateOf(false) }
    var focusedTrendingKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(homeError?.message) {
        homeError?.let { error ->
            onError(error.message, error.isNetworkError) { tmdbViewModel.loadHomeData() }
        }
    }
    LaunchedEffect(operationError?.message) {
        operationError?.let { error ->
            onError(error.message, error.isNetworkError) {
                tmdbViewModel.loadHomeData()
                tmdbViewModel.loadGenres()
                tmdbViewModel.loadTrendingMovies(if (selectedTrendingPeriod == "Today") "day" else "week")
            }
        }
    }

    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val featuredFocus = remember { FocusRequester() }
    val unavailableHomeFocus = remember { FocusRequester() }
    val playFocus = remember { FocusRequester() }
    val listFocus = remember { FocusRequester() }
    val homeScrollState = rememberScrollState()
    // Rows: continue, top rated, trending filters, trending, latest, popular movies,
    // upcoming movies, popular shows, ongoing, airing, genres, recommendations, and My List.
    val rowFocus = remember {
        List(13) { row ->
            val count = when (row) {
                2 -> 2
                10 -> 30
                else -> 9
            }
            List(count) { FocusRequester() }
        }
    }

    LaunchedEffect(trendingMovies, isTrendingLoading, trendingCardFocused, restoreTrendingCardFocus) {
        if (!isTrendingLoading && restoreTrendingCardFocus && !trendingCardFocused) {
            if (trendingMovies.isEmpty()) {
                rowFocus[2].getOrNull(if (selectedTrendingPeriod == "Today") 0 else 1)?.requestFocus()
            } else {
                val targetIndex = focusedTrendingKey
                    ?.let { key -> trendingMovies.indexOfFirst { "${it.mediaType}:${it.id}" == key } }
                    ?.takeIf { it in rowFocus[3].indices }
                    ?: 0
                rowFocus[3].getOrNull(targetIndex)?.requestFocus()
                trendingCardFocused = true
            }
            restoreTrendingCardFocus = false
        }
    }
    val homeEntryFocus = if (featuredItem != null) featuredFocus else unavailableHomeFocus
    val homeTabTargets = mapOf(
        "Home" to homeEntryFocus,
    )
val handleNavigation: (String) -> Unit = { route ->
        when (route) {
            ScreenRoutes.Home -> homeEntryFocus.requestFocus()
            else -> onNavigate(route)
        }
    }

    BrowseFrame(
        selectedTab = "Home",
        onNavigate = handleNavigation,
        focusSelectedTab = true,
        contentEntryFocusRequester = homeEntryFocus,
        tabContentFocusRequesters = homeTabTargets,
    ) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(homeScrollState),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (featuredItem != null) FeaturedBanner(
                featuredMovie = featuredItem,
                featuredFocus = featuredFocus,
                playFocus = playFocus,
                listFocus = listFocus,
                headerFocus = headerFocusRequester,
                firstContinueFocus = rowFocus[0].first(),
                nextContinueFocus = rowFocus[0].getOrElse(1) { rowFocus[0].first() },
                onPlay = {
                    featuredItem?.let { onNavigate(ScreenRoutes.player("movie:${it.id}", it.title)) }
                },
                onDetails = { item -> onNavigate("${ScreenRoutes.MovieDetails}?id=${item.id}") },
                playLabel = if (featuredCanContinue) "▶  Continue" else "▶  Play",
                myListAdded = featuredItem?.let { RexomiProfiles.isSaved(it) } == true,
                onMyList = {
                    featuredItem?.let { movie ->
                        scope.launch {
                            RexomiProfiles.toggleSavedTitle(appContext, movie.title, type = "Movies", mediaItem = movie)
                        }
                    }
                },
                onSectionFocused = {},
                loadingPhase = spotlightPhase,
            ) else {
                if (isHomeLoading) {
                    SpotlightLoader(Modifier.fillMaxWidth().height(270.dp), spotlightPhase, "Finding your next watch")
                } else {
                    val message = (homeState as? UiState.Error)?.message
                        ?: "No Home titles are available right now."
                    Text(message, color = RexomiColors.Primary)
                }
                StaticPill(
                    text = when {
                        isHomeLoading -> "Loading Home…"
                        homeState is UiState.Error -> "Retry Home"
                        else -> "Reload Home"
                    },
                    selected = homeState !is UiState.Loading,
                    modifier = Modifier.focusProperties {
                        if (headerFocusRequester != null) up = headerFocusRequester
                    },
                    focusRequester = unavailableHomeFocus,
                    onClick = {
                        if (!isHomeLoading) tmdbViewModel.loadHomeData()
                    },
                )
            }

            ContinueWatching(
                itemFocusRequesters = rowFocus[0],
                itemUpFocusRequesters = List(rowFocus[0].size) { playFocus },
                itemDownFocusRequesters = rowFocus[1],
                itemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { item -> onNavigate(ScreenRoutes.player(item.contentId, item.title)) },
                onBrowse = { onNavigate(ScreenRoutes.LatestMovies) },
            )

            PosterRail(
                title = "Top Rated",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.topRatedMovies,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[1],
                itemUpFocusRequesters = rowFocus[0],
                itemDownFocusRequesters = rowFocus[2],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.topRatedMovies?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails)
                },
            )

            TrendingSection(
                trendingMovies = trendingMovies,
                isLoading = isTrendingLoading, loadingPhase = spotlightPhase,
                filterFocusRequesters = rowFocus[2],
                filterUpFocusRequesters = rowFocus[1],
                posterFocusRequesters = rowFocus[3],
                posterDownFocusRequesters = rowFocus[4],
                headerFocusRequester = headerFocusRequester,
                onSectionFocused = {},
                onPosterFocusChanged = { index, focused ->
                    trendingCardFocused = focused
                    if (focused) {
                        restoreTrendingCardFocus = true
                        focusedTrendingKey = trendingMovies.getOrNull(index)
                            ?.let { "${it.mediaType}:${it.id}" }
                    } else if (!isTrendingLoading) {
                        restoreTrendingCardFocus = false
                    }
                },
                onPosterClick = { idx ->
                    val item = trendingMovies.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails)
                },
                selectedPeriod = selectedTrendingPeriod,
                onPeriodSelected = { period ->
                    selectedTrendingPeriod = period
                    tmdbViewModel.loadTrendingMovies(if (period == "Today") "day" else "week")
                },
            )

            PosterRail(
                title = "Latest Movies",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.latestMovies,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[4],
                itemUpFocusRequesters = rowFocus[3],
                itemDownFocusRequesters = rowFocus[5],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.latestMovies?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails)
                },
            )
            PosterRail(
                title = "Popular Movies",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.popularMovies,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[5],
                itemUpFocusRequesters = rowFocus[4],
                itemDownFocusRequesters = rowFocus[6],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.popularMovies?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails)
                },
            )
            PosterRail(
                title = "Upcoming Movies",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.upcomingMovies,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[6],
                itemUpFocusRequesters = rowFocus[5],
                itemDownFocusRequesters = rowFocus[7],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.upcomingMovies?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails)
                },
            )
            PosterRail(
                title = "Popular TV Shows",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.popularTvShows,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[7],
                itemUpFocusRequesters = rowFocus[6],
                itemDownFocusRequesters = rowFocus[8],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.popularTvShows?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.TVDetails}?id=${item.id}" else ScreenRoutes.TVDetails)
                },
            )
            PosterRail(
                title = "Ongoing Shows",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.ongoingShows,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[8],
                itemUpFocusRequesters = rowFocus[7],
                itemDownFocusRequesters = rowFocus[9],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.ongoingShows?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.TVDetails}?id=${item.id}" else ScreenRoutes.TVDetails)
                },
            )
            PosterRail(
                title = "Airing Today",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.airingTodayShows,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[9],
                itemUpFocusRequesters = rowFocus[8],
                itemDownFocusRequesters = rowFocus[10],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.airingTodayShows?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.TVDetails}?id=${item.id}" else ScreenRoutes.TVDetails)
                },
            )
            GenreSection(
                genres = tmdbGenres,
                itemFocusRequesters = rowFocus[10],
                itemUpFocusRequesters = rowFocus[9],
                itemDownFocusRequesters = rowFocus[11],
                headerFocusRequester = headerFocusRequester,
                onSectionFocused = {},
                onGenreClick = { genreId, genreName ->
                    onNavigate(ScreenRoutes.genreResults(genreId, genreName))
                },
            )
            PosterRail(
                title = "Recommendations",
                isLoading = isHomeLoading, loadingPhase = spotlightPhase,
                mediaItems = homeData?.recommendations,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[11],
                itemUpFocusRequesters = rowFocus[10],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = homeData?.recommendations?.getOrNull(idx)
                    onNavigate(if (item != null) "${ScreenRoutes.MovieDetails}?id=${item.id}" else ScreenRoutes.MovieDetails)
                },
            )

            val savedItems = RexomiProfiles.savedKeys().mapNotNull { key ->
                RexomiProfiles.savedMediaItem(key)
            }
            PosterRail(
                title = "My List",
                mediaItems = savedItems,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[12],
                itemUpFocusRequesters = rowFocus[11],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = {},
                onItemClick = { idx ->
                    val item = savedItems.getOrNull(idx)
                    if (item != null) {
                        val route = if (item.mediaType == "Shows") ScreenRoutes.TVDetails else ScreenRoutes.MovieDetails
                        onNavigate("$route?id=${item.id}")
                    }
                },
            )
            if (savedItems.isEmpty()) {
                StaticPill(
                    text = "No saved titles yet",
                    modifier = Modifier.focusProperties {
                        up = rowFocus[11].first()
                        if (headerFocusRequester != null) left = headerFocusRequester
                    },
                    focusRequester = rowFocus[12].first(),
                )
            }
        }
    }
}

@Composable
private fun FeaturedBanner(
    featuredMovie: MediaItem? = null,
    featuredFocus: FocusRequester,
    playFocus: FocusRequester,
    listFocus: FocusRequester,
    headerFocus: FocusRequester?,
    firstContinueFocus: FocusRequester,
    nextContinueFocus: FocusRequester,
    onPlay: () -> Unit,
    onDetails: (MediaItem) -> Unit,
    myListAdded: Boolean,
    playLabel: String = "▶  Play",
    onMyList: () -> Unit,
    onSectionFocused: () -> Unit,
    loadingPhase: Float,
) {
    var featuredFocused by remember { mutableStateOf(false) }
    var bannerImageLoaded by remember(featuredMovie?.backdropUrl) { mutableStateOf(false) }
    var bannerImageFailed by remember(featuredMovie?.backdropUrl) { mutableStateOf(false) }
    val title = featuredMovie?.title.orEmpty()
    val meta = featuredMovie?.let { "${it.releaseYear}  •  ${it.mediaType}  •  ★ ${String.format("%.1f", it.rating)}" }.orEmpty()
    val overview = featuredMovie?.overview.orEmpty()

    Row(
        modifier = Modifier.fillMaxWidth().height(270.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1.1f)) {
            Text("01", color = RexomiColors.Surface2, fontSize = 68.sp, fontWeight = FontWeight.Black)
            Text(title, color = RexomiColors.Text, fontSize = 34.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            Text(meta, color = RexomiColors.Primary, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text(overview, color = RexomiColors.Primary, fontSize = 14.sp, maxLines = 3)
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StaticPill(
                    text = playLabel,
                    selected = true,
                    modifier = Modifier.focusProperties {
                        up = featuredFocus
                        down = firstContinueFocus
                        if (headerFocus != null) left = headerFocus
                    },
                    focusRequester = playFocus,
                    onFocusChange = { if (it) onSectionFocused() },
                    onClick = onPlay,
                )
                StaticPill(
                    text = if (myListAdded) "✓  In My List" else "+  My List",
                    modifier = Modifier.focusProperties {
                        down = nextContinueFocus
                        left = playFocus
                    },
                    focusRequester = listFocus,
                    onFocusChange = { if (it) onSectionFocused() },
                    onClick = onMyList,
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(230.dp)
                .focusRequester(featuredFocus)
                .focusProperties {
                    if (headerFocus != null) up = headerFocus
                    down = playFocus
                    left = playFocus
                }
                .onFocusChanged {
                    featuredFocused = it.isFocused
                    if (it.isFocused) onSectionFocused()
                }
                .then(if (featuredFocused) Modifier.border(3.dp, RexomiColors.FocusRing, RoundedCornerShape(24.dp)) else Modifier)
                .clip(RoundedCornerShape(24.dp))
                .clickable { featuredMovie?.let(onDetails) }
                .focusable(),
            contentAlignment = Alignment.Center,
        ) {
            val bgUrl = featuredMovie?.backdropUrl ?: featuredMovie?.posterUrl
            if (!bgUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = bgUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(if (bannerImageLoaded) 1f else 0f),
                    onSuccess = { bannerImageLoaded = true },
                    onError = { bannerImageFailed = true },
                )
                if (!bannerImageLoaded && !bannerImageFailed) SpotlightLoader(Modifier.fillMaxSize(), loadingPhase)
                if (bannerImageFailed) Text("Featured artwork unavailable", color = RexomiColors.Primary)
            } else {
                Text("Featured artwork unavailable", color = RexomiColors.Primary)
            }
        }
    }
}

@Composable
private fun ContinueWatching(
    itemFocusRequesters: List<FocusRequester>,
    itemUpFocusRequesters: List<FocusRequester>,
    itemDownFocusRequesters: List<FocusRequester>,
    itemLeftFocusRequester: FocusRequester?,
    onItemFocused: () -> Unit,
    onItemClick: (PlaybackProgress) -> Unit,
    onBrowse: () -> Unit,
) {
    val continueList = RexomiProfiles.continueWatchingList()
    Column {
        Text("Continue Watching", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (continueList.isEmpty()) {
            StaticPill(
                text = "Explore movies and shows",
                modifier = Modifier.focusProperties {
                    up = focusTarget(itemUpFocusRequesters, 0)!!
                    down = focusTarget(itemDownFocusRequesters, 0)!!
                    if (itemLeftFocusRequester != null) left = itemLeftFocusRequester
                },
                focusRequester = itemFocusRequesters.firstOrNull(),
                onFocusChange = { if (it) onItemFocused() },
                onClick = onBrowse,
            )
        } else {
            LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(continueList.take(itemFocusRequesters.size)) { progressItem ->
                    val index = continueList.indexOf(progressItem).coerceAtMost(itemFocusRequesters.lastIndex)
                    val remainingSec = ((progressItem.durationMs - progressItem.positionMs) / 1000).coerceAtLeast(0)
                    ContinueWatchingCard(
                        title = progressItem.title,
                        subtitle = "${remainingSec}s left",
                        progressFraction = progressItem.progressFraction,
                        focusRequester = itemFocusRequesters[index],
                        upFocusRequester = focusTarget(itemUpFocusRequesters, index),
                        downFocusRequester = focusTarget(itemDownFocusRequesters, index),
                        leftFocusRequester = if (index == 0) itemLeftFocusRequester else null,
                        onFocused = onItemFocused,
                        onClick = { onItemClick(progressItem) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    title: String,
    subtitle: String,
    progressFraction: Float,
    focusRequester: FocusRequester,
    upFocusRequester: FocusRequester?,
    downFocusRequester: FocusRequester?,
    leftFocusRequester: FocusRequester?,
    onFocused: () -> Unit,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Row(
        modifier = Modifier
            .focusRequester(focusRequester)
            .focusProperties {
                if (upFocusRequester != null) up = upFocusRequester
                if (downFocusRequester != null) down = downFocusRequester
                if (leftFocusRequester != null) left = leftFocusRequester
            }
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) {
                    onFocused()
                    scope.launch { bringIntoViewRequester.bringIntoView() }
                }
            }
            .background(RexomiColors.Surface1, shape)
            .then(if (focused) Modifier.border(3.dp, RexomiColors.FocusRing, shape) else Modifier)
            .clickable(onClick = onClick)
            .focusable()
            .padding(9.dp)
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .padding(end = 9.dp)
                .background(RexomiColors.Surface2, RoundedCornerShape(50))
                .padding(horizontal = 9.dp, vertical = 6.dp),
        ) {
            Text("▶", color = RexomiColors.Text, fontSize = 10.sp)
        }
        Column(Modifier.width(130.dp)) {
            Text(title, color = RexomiColors.Text, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, color = RexomiColors.Primary, fontSize = 9.sp, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().height(3.dp).background(RexomiColors.Surface2, RoundedCornerShape(4.dp))) {
                Box(Modifier.fillMaxWidth(progressFraction).height(3.dp).background(RexomiColors.Accent, RoundedCornerShape(4.dp)))
            }
        }
    }
}

@Composable
private fun TrendingSection(
    trendingMovies: List<MediaItem> = emptyList(),
    isLoading: Boolean = false,
    loadingPhase: Float = 0f,
    filterFocusRequesters: List<FocusRequester>,
    filterUpFocusRequesters: List<FocusRequester>,
    posterFocusRequesters: List<FocusRequester>,
    posterDownFocusRequesters: List<FocusRequester>,
    headerFocusRequester: FocusRequester?,
    onSectionFocused: () -> Unit,
    onPosterFocusChanged: (Int, Boolean) -> Unit,
    onPosterClick: (Int) -> Unit,
    selectedPeriod: String,
    onPeriodSelected: (String) -> Unit,
) {

    Column {
        Text("Trending", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Today", "This Week").forEachIndexed { index, label ->
                StaticPill(
                    text = label,
                    selected = label == selectedPeriod,
                    modifier = Modifier.focusProperties {
                        up = focusTarget(filterUpFocusRequesters, index)!!
                        down = if (isLoading || trendingMovies.isEmpty()) FocusRequester.Cancel else posterFocusRequesters.first()
                        if (index == 0 && headerFocusRequester != null) left = headerFocusRequester
                    },
                    focusRequester = filterFocusRequesters[index],
                    onFocusChange = { if (it) onSectionFocused() },
                    onClick = {

                        onPeriodSelected(label)
                    },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        PosterRail(
            title = "Trending $selectedPeriod",
            isLoading = isLoading,
            loadingPhase = loadingPhase,
            mediaItems = trendingMovies.ifEmpty { null },
            posterHeight = 112.dp,
            itemFocusRequesters = posterFocusRequesters,
            itemUpFocusRequesters = List(posterFocusRequesters.size) {
                filterFocusRequesters[if (selectedPeriod == "Today") 0 else 1]
            },
            itemDownFocusRequesters = posterDownFocusRequesters,
            firstItemLeftFocusRequester = headerFocusRequester,
            onItemFocused = { onSectionFocused() },
            onItemFocusChanged = onPosterFocusChanged,
            onItemClick = onPosterClick,
        )
    }
}

@Composable
private fun GenreSection(
    genres: List<Pair<Int, String>>,
    itemFocusRequesters: List<FocusRequester>,
    itemUpFocusRequesters: List<FocusRequester>,
    itemDownFocusRequesters: List<FocusRequester>,
    headerFocusRequester: FocusRequester?,
    onSectionFocused: () -> Unit,
    onGenreClick: (Int, String) -> Unit,
) {
    Column {
        Text("Genres", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(genres) { (genreId, genre) ->
                val index = genres.indexOfFirst { it.first == genreId }
                GenreCard(
                    genre = genre,
                    focusRequester = itemFocusRequesters[index],
                    upFocusRequester = focusTarget(itemUpFocusRequesters, index),
                    downFocusRequester = focusTarget(itemDownFocusRequesters, index),
                    leftFocusRequester = if (index == 0) headerFocusRequester else null,
                    onFocused = onSectionFocused,
                    onClick = { onGenreClick(genreId, genre) },
                )
            }
        }
    }
}

@Composable
private fun GenreCard(
    genre: String,
    focusRequester: FocusRequester,
    upFocusRequester: FocusRequester?,
    downFocusRequester: FocusRequester?,
    leftFocusRequester: FocusRequester?,
    onFocused: () -> Unit,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Box(
        modifier = Modifier
            .focusRequester(focusRequester)
            .focusProperties {
                if (upFocusRequester != null) up = upFocusRequester
                if (downFocusRequester != null) down = downFocusRequester
                if (leftFocusRequester != null) left = leftFocusRequester
            }
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) {
                    onFocused()
                    scope.launch { bringIntoViewRequester.bringIntoView() }
                }
            }
            .background(if (focused) RexomiColors.Surface2 else RexomiColors.Surface1, shape)
            .then(if (focused) Modifier.border(3.dp, RexomiColors.FocusRing, shape) else Modifier)
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Text(genre, color = RexomiColors.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

private fun focusTarget(targets: List<FocusRequester>, index: Int): FocusRequester? =
    targets.getOrNull(index.coerceAtMost(targets.lastIndex))
=======
package com.rexomi.tv.presentation.home

import androidx.compose.runtime.Composable
import com.rexomi.tv.core.common.ScreenPlaceholder

@Composable
fun HomeScreen() {
    ScreenPlaceholder("Home Screen")
}
>>>>>>> origin/master
