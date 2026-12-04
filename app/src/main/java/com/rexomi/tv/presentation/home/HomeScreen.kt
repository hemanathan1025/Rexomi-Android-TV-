package com.rexomi.tv.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.GenreTile
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val listState = rememberLazyListState()
    val listFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        listFocusRequester.requestFocus()
    }

    val selectedTab by remember {
        derivedStateOf {
            when (listState.firstVisibleItemIndex) {
                in 3..5, 7, 8 -> "Movies"
                6 -> "My List"
                in 9..11 -> "Shows"
                else -> "Home"
            }
        }
    }

    BrowseFrame(
        selectedTab = selectedTab,
        onNavigate = onNavigate,
        onTabSelected = { tab ->
            when (tab) {
                "Home" -> scope.launch { listState.animateScrollToItem(0) }
                "Movies" -> scope.launch { listState.animateScrollToItem(3) }
                "Shows" -> scope.launch { listState.animateScrollToItem(9) }
                "My List" -> scope.launch { listState.animateScrollToItem(6) }
                else -> onNavigate(ScreenRoutes.Search)
            }
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .focusRequester(listFocusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) {
                        false
                    } else {
                        when (event.key) {
                            Key.DirectionDown -> {
                                val current = listState.firstVisibleItemIndex
                                val target = (current + 1).coerceAtMost(11)
                                if (target == current) {
                                    false
                                } else {
                                    scope.launch { listState.animateScrollToItem(target) }
                                    true
                                }
                            }
                            Key.DirectionUp -> {
                                val current = listState.firstVisibleItemIndex
                                val target = (current - 1).coerceAtLeast(0)
                                if (target == current) {
                                    false
                                } else {
                                    scope.launch { listState.animateScrollToItem(target) }
                                    true
                                }
                            }
                            else -> false
                        }
                    }
                },
            state = listState,
            verticalArrangement = Arrangement.spacedBy(22.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            item { FeaturedSection() }
            item { ContinueWatching() }
            item { PosterRail("Trending this week", posterHeight = 82.dp, selectedFirst = true) }
            item { PosterRail("Top Rated", posterHeight = 76.dp) }
            item { HomeGenresSection() }
            item { PosterRail("Recommended for you", count = 8, posterHeight = 82.dp) }
            item { MyListSection() }
            item { PosterRail("Latest Movies", posterHeight = 82.dp) }
            item { PosterRail("Popular Movies", posterHeight = 82.dp) }
            item { PosterRail("Popular TV Shows", posterHeight = 82.dp, selectedFirst = true) }
            item { PosterRail("Ongoing Shows", posterHeight = 82.dp) }
            item { PosterRail("Airing Today", posterHeight = 82.dp) }
        }
    }
}

@Composable
private fun FeaturedSection() {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StaticPill("▶  Play", selected = true)
                StaticPill("+  My List")
            }
        }
        Row(
            modifier = Modifier.weight(1f).height(230.dp),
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
private fun HomeGenresSection() {
    Column {
        Text("Genres", color = RexomiColors.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        listOf(
            "Action", "Comedy", "Drama", "Sci-Fi",
            "Horror", "Romance", "Thriller", "Animation",
            "Documentary", "Family", "Fantasy", "Crime",
        ).chunked(4).forEach { genres ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                genres.forEach { genre ->
                    GenreTile(
                        name = genre,
                        modifier = Modifier.weight(1f),
                        selected = genre == "Action",
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MyListSection() {
    Column {
        Text("My List", color = RexomiColors.Text, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Films  •  Series", color = RexomiColors.Primary, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StaticPill("All", selected = true)
            StaticPill("Movies")
            StaticPill("Shows")
        }
        Spacer(Modifier.height(8.dp))
        PosterRail("Saved for later", count = 8, posterHeight = 112.dp, selectedFirst = true)
    }
}

@Composable
private fun ContinueWatching() {
    Column {
        Text("Continue watching", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { index ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .background(RexomiColors.Surface1, RoundedCornerShape(12.dp))
                        .padding(9.dp),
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
                        Text("Title ${index + 1}", color = RexomiColors.Text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("S1  E${index + 1}  •  24 min left", color = RexomiColors.Primary, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}
