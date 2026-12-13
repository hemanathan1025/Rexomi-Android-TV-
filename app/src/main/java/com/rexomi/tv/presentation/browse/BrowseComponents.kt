package com.rexomi.tv.presentation.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.tv.material3.Text
import com.rexomi.tv.R
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import androidx.compose.runtime.key
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.components.controls.SpotlightLoader
import com.rexomi.tv.components.controls.NavigationItem
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.profile.ProfileAvatar
import com.rexomi.tv.core.theme.RexomiColors
import kotlinx.coroutines.launch

private val tabs = listOf(
    "Home" to ScreenRoutes.Home,
    "Search" to ScreenRoutes.Search,
    "Movies" to ScreenRoutes.LatestMovies,
    "Shows" to ScreenRoutes.PopularContent,
    "My List" to ScreenRoutes.MyList,
)

private val tabIcons = mapOf(
    "Home" to "⌂",
    "Search" to "⌕",
    "Movies" to "▣",
    "Shows" to "▤",
    "My List" to "＋",
)

@Composable
internal fun BrowseFrame(
    selectedTab: String,
    onNavigate: (String) -> Unit,
    focusSelectedTab: Boolean = true,
    compactHeader: Boolean = false,
    contentEntryFocusRequester: FocusRequester? = null,
    tabContentFocusRequesters: Map<String, FocusRequester> = emptyMap(),
    content: @Composable ColumnScope.(FocusRequester?) -> Unit,
) {
    val focusRequesters = remember {
        (tabs.map { it.first } + "Profile").associateWith { FocusRequester() }
    }
    val selectedRequester = focusRequesters[selectedTab]
    var drawerHasFocus by remember { mutableStateOf(false) }
    val drawerWidth by animateDpAsState(
        targetValue = if (drawerHasFocus) 244.dp else 78.dp,
        animationSpec = tween(durationMillis = 220),
        label = "sidebarWidth",
    )
    LaunchedEffect(selectedTab, focusSelectedTab) {
        if (focusSelectedTab) selectedRequester?.requestFocus()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(RexomiColors.Background),
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.width(78.dp).fillMaxHeight())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 24.dp, end = 28.dp, top = 20.dp, bottom = 20.dp)
                    .focusProperties {
                        if (selectedRequester != null) left = selectedRequester
                    },
            ) {
                content(selectedRequester)
            }
        }

        Column(
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.TopStart)
                .width(drawerWidth)
                .fillMaxHeight()
                .zIndex(1f)
                .shadow(if (drawerHasFocus) 18.dp else 0.dp, RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp))
                .background(RexomiColors.Surface1.copy(alpha = if (drawerHasFocus) 1f else 0.72f), RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp))
                .padding(start = 14.dp, end = 12.dp, top = 20.dp, bottom = 18.dp)
                .onFocusChanged { drawerHasFocus = it.hasFocus }
                .focusGroup(),
        ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    contentAlignment = if (drawerHasFocus) androidx.compose.ui.Alignment.CenterStart else androidx.compose.ui.Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier.padding(start = if (drawerHasFocus) 10.dp else 0.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.rexomi_logo_mark),
                            contentDescription = "Rexomi logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(if (drawerHasFocus) 32.dp else 34.dp),
                        )
                        if (drawerHasFocus) {
                            Text("Rexomi", color = RexomiColors.Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
                tabs.forEachIndexed { index, (label, route) ->
                    val active = label == selectedTab
                    var focused by remember { mutableStateOf(false) }
                    val shape = RoundedCornerShape(14.dp)
                    val entryFocus = tabContentFocusRequesters[label]
                        ?: if (label == selectedTab) contentEntryFocusRequester else null
                    val previousFocus = if (index == 0) {
                        FocusRequester.Cancel
                    } else {
                        focusRequesters.getValue(tabs[index - 1].first)
                    }
                    val nextFocus = focusRequesters.getValue(tabs.getOrNull(index + 1)?.first ?: "Profile")
                    Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .height(48.dp)
                        .focusRequester(focusRequesters.getValue(label))
                        .focusProperties {
                            up = previousFocus
                            down = nextFocus
                            left = FocusRequester.Cancel
                            right = entryFocus ?: FocusRequester.Cancel
                        }
                        .onFocusChanged {
                            focused = it.isFocused
                            if (it.isFocused) {
                                drawerHasFocus = true
                                if (!active) onNavigate(route)
                            }

                        }
                        .clip(shape)
                        .background(if (active || focused) RexomiColors.Accent else Color.Transparent)
                        .then(if (focused) Modifier.border(2.dp, RexomiColors.FocusRing, shape) else Modifier)
                        .clickable { onNavigate(route) }
                        .focusable()
                        .padding(horizontal = 12.dp),
                    contentAlignment = androidx.compose.ui.Alignment.CenterStart,
                    ) {
                        NavigationItem(tabIcons[label].orEmpty(), label, active, focused, expanded = drawerHasFocus)
                    }
                }
                Spacer(Modifier.weight(1f))

                var profileFocused by remember { mutableStateOf(false) }
                val activeProfile = RexomiProfiles.activeProfile
                Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequesters.getValue("Profile"))
                    .focusProperties {
                        up = focusRequesters.getValue(tabs.last().first)
                        down = FocusRequester.Cancel
                        left = FocusRequester.Cancel
                        right = contentEntryFocusRequester ?: FocusRequester.Cancel
                    }
                    .onFocusChanged {
                        profileFocused = it.isFocused
                        if (it.isFocused) {
                            drawerHasFocus = true
                            if (selectedTab != "Profile") onNavigate(ScreenRoutes.Profile)
                        }
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (profileFocused) RexomiColors.Accent else Color.Transparent)
                    .then(if (profileFocused) Modifier.border(2.dp, RexomiColors.FocusRing, RoundedCornerShape(14.dp)) else Modifier)
                    .clickable { onNavigate(ScreenRoutes.Profile) }
                    .focusable()
                    .padding(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(32.dp).background(RexomiColors.Surface1, CircleShape), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    ProfileAvatar(activeProfile.avatarStyle, activeProfile.avatarSeed, Modifier.size(32.dp).clip(CircleShape))
                }
                if (drawerHasFocus) Text(activeProfile.name, color = if (profileFocused) RexomiColors.Background else RexomiColors.Text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
        }
    }
}

@Composable
internal fun PosterRail(
    title: String,
    sectionModifier: Modifier = Modifier,
    isLoading: Boolean = false,
    loadingPhase: Float = 0f,
    count: Int = 0,
    itemTitles: List<String>? = null,
    mediaItems: List<MediaItem>? = null,
    posterHeight: Dp = 112.dp,
    selectedFirst: Boolean = false,
    firstItemFocusRequester: FocusRequester? = null,
    firstItemUpFocusRequester: FocusRequester? = null,
    firstItemLeftFocusRequester: FocusRequester? = null,
    itemFocusRequesters: List<FocusRequester>? = null,
    itemUpFocusRequesters: List<FocusRequester>? = null,
    itemDownFocusRequesters: List<FocusRequester>? = null,
    onItemFocused: (Int) -> Unit = {},
    onItemFocusChanged: (Int, Boolean) -> Unit = { _, _ -> },
    onItemClick: (Int) -> Unit = {},
) {
    Column(modifier = sectionModifier) {
        Text(title, color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        LazyRow(
            modifier = Modifier.focusGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isLoading) {
                items(5) {
                    SpotlightLoader(
                        modifier = Modifier.width(104.dp).height(posterHeight).clip(
                            RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 3.dp, bottomStart = 3.dp),
                        ),
                        phase = loadingPhase,
                    )
                }
            } else {
              val totalCount = mediaItems?.size ?: itemTitles?.size ?: count
              items(
                count = totalCount,
                key = { index ->
                    mediaItems?.getOrNull(index)?.let { "${it.mediaType}:${it.id}" }
                        ?: itemTitles?.getOrNull(index)?.let { "title:$it" }
                        ?: "poster:$index"
                },
              ) { index ->
                val cardTitle = mediaItems?.getOrNull(index)?.title
                    ?: itemTitles?.getOrNull(index).orEmpty()
                val cardPosterUrl = mediaItems?.getOrNull(index)?.posterUrl

                PosterCard(
                    index = index,
                    title = cardTitle,
                    posterUrl = cardPosterUrl,
                    posterHeight = posterHeight,
                    loadingPhase = loadingPhase,
                    initialFocus = focusTarget(itemFocusRequesters, index)
                        ?: if (index == 0) firstItemFocusRequester else null,
                    upFocusRequester = focusTarget(itemUpFocusRequesters, index)
                        ?: if (index == 0) firstItemUpFocusRequester else null,
                    downFocusRequester = focusTarget(itemDownFocusRequesters, index),
                    leftFocusRequester = if (index == 0) firstItemLeftFocusRequester else null,
                    selected = selectedFirst && index == 0,
                    onFocused = { onItemFocused(index) },
                    onFocusChanged = { focused -> onItemFocusChanged(index, focused) },
                    onClick = { onItemClick(index) },
                )
              }
            }
        }
    }
}

private fun focusTarget(targets: List<FocusRequester>?, index: Int): FocusRequester? =
    targets?.takeIf { it.isNotEmpty() }?.get(index.coerceAtMost(targets.lastIndex))

@Composable
private fun PosterCard(
    index: Int,
    title: String,
    posterUrl: String? = null,
    posterHeight: Dp,
    loadingPhase: Float,
    initialFocus: FocusRequester?,
    upFocusRequester: FocusRequester?,
    downFocusRequester: FocusRequester?,
    leftFocusRequester: FocusRequester?,
    selected: Boolean,
    onFocused: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 3.dp, bottomStart = 3.dp)
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.width(104.dp)) {
        val posterShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 3.dp, bottomStart = 3.dp)
        key(posterUrl) {
          var imageLoaded by remember { mutableStateOf(posterUrl.isNullOrBlank()) }
          var imageFailed by remember { mutableStateOf(false) }
          val imageAlpha by animateFloatAsState(if (imageLoaded) 1f else 0f, tween(850), label = "posterFade")
        Box(
            modifier = Modifier
                .then(if (initialFocus != null) Modifier.focusRequester(initialFocus) else Modifier)
                .then(
                    if (upFocusRequester != null || downFocusRequester != null || leftFocusRequester != null) {
                        Modifier.focusProperties {
                            if (upFocusRequester != null) up = upFocusRequester
                            if (downFocusRequester != null) down = downFocusRequester
                            if (leftFocusRequester != null) left = leftFocusRequester
                        }
                    } else Modifier,
                )
                .bringIntoViewRequester(bringIntoViewRequester)
                .onFocusChanged {
                    focused = it.isFocused
                    onFocusChanged(it.isFocused)
                    if (it.isFocused) {
                        onFocused()
                        scope.launch { bringIntoViewRequester.bringIntoView() }
                    }
                }
                .fillMaxWidth()
                .height(posterHeight)
                .clip(posterShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (index % 2 == 0) Color(0xFF344238) else Color(0xFF29362E),
                            Color(0xFF151719),
                        ),
                    ),
                )
                .then(
                    when {
                        focused -> Modifier.border(3.dp, RexomiColors.FocusRing, shape)
                        selected -> Modifier.border(2.dp, RexomiColors.Text, shape)
                        else -> Modifier
                    },
                )
                .clickable(onClick = onClick)
                .focusable(),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            if (!posterUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(imageAlpha),
                    onSuccess = { imageLoaded = true },
                    onError = { imageFailed = true },
                )
                if (!imageLoaded && !imageFailed) {
                    SpotlightLoader(Modifier.fillMaxSize(), phase = loadingPhase)
                }
                if (imageFailed) {
                    Text("Artwork unavailable", color = RexomiColors.Primary, fontSize = 9.sp)
                }
            } else {
                Text("Artwork unavailable", color = RexomiColors.Primary, fontSize = 9.sp)
            }
        }
        }
        Text(
            text = title,
            modifier = Modifier.padding(top = 4.dp),
            color = if (focused) RexomiColors.Accent else RexomiColors.Primary,
            fontSize = 9.sp,
            maxLines = 1
        )
    }
}

@Composable
internal fun GenreTile(
    name: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit = {},
) {
    var focused by remember(name) { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(if (selected || focused) RexomiColors.Accent else RexomiColors.Surface1)
            .then(if (focused) Modifier.border(3.dp, RexomiColors.FocusRing, shape) else if (selected) Modifier.border(2.dp, RexomiColors.Text, shape) else Modifier)
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(name, color = if (selected || focused) RexomiColors.Background else RexomiColors.Text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun StaticPill(
    text: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onFocusChange: (Boolean) -> Unit = {},
    onClick: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Box(
        modifier = Modifier
            .then(modifier)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged {
                focused = it.isFocused
                onFocusChange(it.isFocused)
                if (it.isFocused) scope.launch { bringIntoViewRequester.bringIntoView() }
            }
            .clip(CircleShape)
            .background(if (selected || focused) RexomiColors.Accent else RexomiColors.Surface1)
            .then(if (focused) Modifier.border(2.dp, RexomiColors.FocusRing, shape) else Modifier)
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 13.dp, vertical = 7.dp),
    ) {
        Text(
            text = text,
            color = if (selected || focused) RexomiColors.Background else RexomiColors.Text,
            fontSize = 11.sp,
        )
    }
}
