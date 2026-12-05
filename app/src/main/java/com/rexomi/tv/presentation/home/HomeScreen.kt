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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.launch

private val genreNames = listOf("Action", "Comedy", "Drama", "Sci-Fi", "Horror", "Romance", "Thriller", "Animation")

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    shortcutRoute: String? = null,
    onShortcutHandled: () -> Unit = {},
) {
    var highlightedTab by remember { mutableStateOf("Home") }
    var suppressTabAutofocus by remember { mutableStateOf(false) }
    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val featuredFocus = remember { FocusRequester() }
    val playFocus = remember { FocusRequester() }
    val listFocus = remember { FocusRequester() }
    val movieShortcutBringRequester = remember { BringIntoViewRequester() }
    val showShortcutBringRequester = remember { BringIntoViewRequester() }
    val myListShortcutBringRequester = remember { BringIntoViewRequester() }
    val homeScrollState = rememberScrollState()
    // Rows: continue, top rated, trending filters, trending, latest, popular movies,
    // upcoming movies, popular shows, ongoing, airing, genres, recommendations, and My List.
    val rowFocus = remember {
        List(13) { row ->
            val count = when (row) {
                2 -> 2
                10 -> genreNames.size
                else -> 9
            }
            List(count) { FocusRequester() }
        }
    }
    val homeTabTargets = mapOf(
        "Home" to featuredFocus,
        "Movies" to rowFocus[4].first(),
        "Shows" to rowFocus[7].first(),
        "My List" to rowFocus[12].first(),
    )
    val handleNavigation: (String) -> Unit = { route ->
        val target = when (route) {
            ScreenRoutes.Home -> featuredFocus
            ScreenRoutes.LatestMovies -> rowFocus[4].first()
            ScreenRoutes.PopularContent -> rowFocus[7].first()
            ScreenRoutes.MyList -> rowFocus[12].first()
            else -> null
        }
        if (target != null) target.requestFocus() else onNavigate(route)
    }

    LaunchedEffect(shortcutRoute) {
        val shortcut = when (shortcutRoute) {
            ScreenRoutes.Home -> featuredFocus to null
            ScreenRoutes.LatestMovies -> rowFocus[4].first() to movieShortcutBringRequester
            ScreenRoutes.PopularContent -> rowFocus[7].first() to showShortcutBringRequester
            ScreenRoutes.MyList -> rowFocus[12].first() to myListShortcutBringRequester
            else -> null
        }
        val target = shortcut?.first
        val bringRequester = shortcut?.second
        if (target != null) {
            suppressTabAutofocus = shortcutRoute != ScreenRoutes.Home
            if (bringRequester != null) {
                bringRequester.bringIntoView()
                withFrameNanos { }
            }
            target.requestFocus()
            onShortcutHandled()
        }
    }

    BrowseFrame(
        selectedTab = "Home",
        highlightedTab = highlightedTab,
        onNavigate = handleNavigation,
        focusSelectedTab = !suppressTabAutofocus,
        contentEntryFocusRequester = featuredFocus,
        tabContentFocusRequesters = homeTabTargets,
    ) { headerFocusRequester ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(homeScrollState),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            FeaturedBanner(
                featuredFocus = featuredFocus,
                playFocus = playFocus,
                listFocus = listFocus,
                headerFocus = headerFocusRequester,
                firstContinueFocus = rowFocus[0].first(),
                nextContinueFocus = rowFocus[0].getOrElse(1) { rowFocus[0].first() },
                onPlay = { onNavigate(ScreenRoutes.MovieDetails) },
                myListAdded = RexomiProfiles.isSaved("Featured Title"),
                onMyList = { scope.launch { RexomiProfiles.toggleSavedTitle(appContext, "Featured Title") } },
                onSectionFocused = { highlightedTab = "Home" },
            )

            ContinueWatching(
                itemFocusRequesters = rowFocus[0],
                itemUpFocusRequesters = List(rowFocus[0].size) { playFocus },
                itemDownFocusRequesters = rowFocus[1],
                itemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Home" },
                onItemClick = { onNavigate(ScreenRoutes.MovieDetails) },
            )

            PosterRail(
                title = "Top Rated",
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[1],
                itemUpFocusRequesters = rowFocus[0],
                itemDownFocusRequesters = rowFocus[2],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Movies" },
                onItemClick = { onNavigate(ScreenRoutes.MovieDetails) },
            )

            TrendingSection(
                filterFocusRequesters = rowFocus[2],
                filterUpFocusRequesters = rowFocus[1],
                posterFocusRequesters = rowFocus[3],
                posterDownFocusRequesters = rowFocus[4],
                headerFocusRequester = headerFocusRequester,
                onSectionFocused = { highlightedTab = "Home" },
                onPosterClick = { onNavigate(ScreenRoutes.MovieDetails) },
            )

            PosterRail(
                title = "Latest Movies",
                sectionModifier = Modifier.bringIntoViewRequester(movieShortcutBringRequester),
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[4],
                itemUpFocusRequesters = rowFocus[3],
                itemDownFocusRequesters = rowFocus[5],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Movies" },
                onItemClick = { onNavigate(ScreenRoutes.MovieDetails) },
            )
            PosterRail(
                title = "Popular Movies",
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[5],
                itemUpFocusRequesters = rowFocus[4],
                itemDownFocusRequesters = rowFocus[6],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Movies" },
                onItemClick = { onNavigate(ScreenRoutes.MovieDetails) },
            )
            PosterRail(
                title = "Upcoming Movies",
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[6],
                itemUpFocusRequesters = rowFocus[5],
                itemDownFocusRequesters = rowFocus[7],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Movies" },
                onItemClick = { onNavigate(ScreenRoutes.MovieDetails) },
            )
            PosterRail(
                title = "Popular TV Shows",
                sectionModifier = Modifier.bringIntoViewRequester(showShortcutBringRequester),
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[7],
                itemUpFocusRequesters = rowFocus[6],
                itemDownFocusRequesters = rowFocus[8],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Shows" },
                onItemClick = { onNavigate(ScreenRoutes.TVDetails) },
            )
            PosterRail(
                title = "Ongoing Shows",
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[8],
                itemUpFocusRequesters = rowFocus[7],
                itemDownFocusRequesters = rowFocus[9],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Shows" },
                onItemClick = { onNavigate(ScreenRoutes.TVDetails) },
            )
            PosterRail(
                title = "Airing Today",
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[9],
                itemUpFocusRequesters = rowFocus[8],
                itemDownFocusRequesters = rowFocus[10],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Shows" },
                onItemClick = { onNavigate(ScreenRoutes.TVDetails) },
            )
            GenreSection(
                itemFocusRequesters = rowFocus[10],
                itemUpFocusRequesters = rowFocus[9],
                itemDownFocusRequesters = rowFocus[11],
                headerFocusRequester = headerFocusRequester,
                onSectionFocused = { highlightedTab = "Movies" },
                onGenreClick = { onNavigate(ScreenRoutes.Genres) },
            )
            PosterRail(
                title = "Recommendations",
                count = 8,
                posterHeight = 112.dp,
                itemFocusRequesters = rowFocus[11],
                itemUpFocusRequesters = rowFocus[10],
                itemDownFocusRequesters = rowFocus[12],
                firstItemLeftFocusRequester = headerFocusRequester,
                onItemFocused = { highlightedTab = "Movies" },
                onItemClick = { onNavigate(ScreenRoutes.MovieDetails) },
            )
            if (RexomiProfiles.savedTitles().isEmpty()) {
                EmptyMyListSection(
                    sectionModifier = Modifier.bringIntoViewRequester(myListShortcutBringRequester),
                    focusRequester = rowFocus[12].first(),
                    upFocusRequester = rowFocus[11].first(),
                    leftFocusRequester = headerFocusRequester,
                    onSectionFocused = { highlightedTab = "My List" },
                    onBrowse = { onNavigate(ScreenRoutes.LatestMovies) },
                )
            } else {
                PosterRail(
                    title = "My List",
                    sectionModifier = Modifier.bringIntoViewRequester(myListShortcutBringRequester),
                    itemTitles = RexomiProfiles.savedTitles().take(rowFocus[12].size),
                    posterHeight = 112.dp,
                    itemFocusRequesters = rowFocus[12],
                    itemUpFocusRequesters = rowFocus[11],
                    firstItemLeftFocusRequester = headerFocusRequester,
                    onItemFocused = { highlightedTab = "My List" },
                    onItemClick = { onNavigate(ScreenRoutes.MovieDetails) },
                )
            }
        }
    }
}

@Composable
private fun FeaturedBanner(
    featuredFocus: FocusRequester,
    playFocus: FocusRequester,
    listFocus: FocusRequester,
    headerFocus: FocusRequester?,
    firstContinueFocus: FocusRequester,
    nextContinueFocus: FocusRequester,
    onPlay: () -> Unit,
    myListAdded: Boolean,
    onMyList: () -> Unit,
    onSectionFocused: () -> Unit,
) {
    var featuredFocused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().height(270.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1.1f)) {
            Text("01", color = RexomiColors.Surface2, fontSize = 68.sp, fontWeight = FontWeight.Black)
            Text("Featured Title", color = RexomiColors.Text, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("2026  •  Sci-Fi  •  2h 04m  •  ★ 8.6", color = RexomiColors.Primary, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text("A journey beyond the stars begins here.", color = RexomiColors.Primary, fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StaticPill(
                    text = "▶  Play",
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
        Row(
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
                .then(if (featuredFocused) Modifier.border(3.dp, RexomiColors.FocusRing, RoundedCornerShape(40.dp)) else Modifier)
                .clickable(onClick = onPlay)
                .focusable(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height((100 + index * 24).dp)
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF344238), Color(0xFF111315))),
                            RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
                        ),
                )
            }
        }
    }
}

@Composable
private fun EmptyMyListSection(
    sectionModifier: Modifier,
    focusRequester: FocusRequester,
    upFocusRequester: FocusRequester,
    leftFocusRequester: FocusRequester?,
    onSectionFocused: () -> Unit,
    onBrowse: () -> Unit,
) {
    Column(modifier = sectionModifier) {
        Text("My List", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        StaticPill(
            text = "Your list is empty · Browse movies",
            modifier = Modifier.focusProperties {
                up = upFocusRequester
                if (leftFocusRequester != null) left = leftFocusRequester
            },
            focusRequester = focusRequester,
            onFocusChange = { if (it) onSectionFocused() },
            onClick = onBrowse,
        )
    }
}

@Composable
private fun ContinueWatching(
    itemFocusRequesters: List<FocusRequester>,
    itemUpFocusRequesters: List<FocusRequester>,
    itemDownFocusRequesters: List<FocusRequester>,
    itemLeftFocusRequester: FocusRequester?,
    onItemFocused: () -> Unit,
    onItemClick: (Int) -> Unit,
) {
    Column {
        Text("Continue Watching", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(itemFocusRequesters.indices.toList()) { index ->
                ContinueWatchingCard(
                    index = index + 1,
                    focusRequester = itemFocusRequesters[index],
                    upFocusRequester = focusTarget(itemUpFocusRequesters, index),
                    downFocusRequester = focusTarget(itemDownFocusRequesters, index),
                    leftFocusRequester = if (index == 0) itemLeftFocusRequester else null,
                    onFocused = onItemFocused,
                    onClick = { onItemClick(index) },
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    index: Int,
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
            .height(48.dp),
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
        Column {
            Text("Title $index", color = RexomiColors.Text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("S1  E$index  •  24 min left", color = RexomiColors.Primary, fontSize = 9.sp)
        }
    }
}

@Composable
private fun TrendingSection(
    filterFocusRequesters: List<FocusRequester>,
    filterUpFocusRequesters: List<FocusRequester>,
    posterFocusRequesters: List<FocusRequester>,
    posterDownFocusRequesters: List<FocusRequester>,
    headerFocusRequester: FocusRequester?,
    onSectionFocused: () -> Unit,
    onPosterClick: (Int) -> Unit,
) {
    var selectedPeriod by remember { mutableStateOf("Today") }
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
                        down = focusTarget(posterFocusRequesters, index)!!
                        if (index == 0 && headerFocusRequester != null) left = headerFocusRequester
                    },
                    focusRequester = filterFocusRequesters[index],
                    onFocusChange = { if (it) onSectionFocused() },
                    onClick = { selectedPeriod = label },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        PosterRail(
            title = "Trending $selectedPeriod",
            posterHeight = 112.dp,
            itemFocusRequesters = posterFocusRequesters,
            itemUpFocusRequesters = filterFocusRequesters,
            itemDownFocusRequesters = posterDownFocusRequesters,
            firstItemLeftFocusRequester = headerFocusRequester,
            onItemFocused = { onSectionFocused() },
            onItemClick = onPosterClick,
        )
    }
}

@Composable
private fun GenreSection(
    itemFocusRequesters: List<FocusRequester>,
    itemUpFocusRequesters: List<FocusRequester>,
    itemDownFocusRequesters: List<FocusRequester>,
    headerFocusRequester: FocusRequester?,
    onSectionFocused: () -> Unit,
    onGenreClick: (String) -> Unit,
) {
    Column {
        Text("Genres", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(genreNames) { genre ->
                val index = genreNames.indexOf(genre)
                GenreCard(
                    genre = genre,
                    focusRequester = itemFocusRequesters[index],
                    upFocusRequester = focusTarget(itemUpFocusRequesters, index),
                    downFocusRequester = focusTarget(itemDownFocusRequesters, index),
                    leftFocusRequester = if (index == 0) headerFocusRequester else null,
                    onFocused = onSectionFocused,
                    onClick = { onGenreClick(genre) },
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
