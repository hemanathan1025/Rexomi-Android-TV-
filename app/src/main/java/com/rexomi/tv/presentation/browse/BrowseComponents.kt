package com.rexomi.tv.presentation.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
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
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import androidx.compose.runtime.key
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.rexomi.tv.data.model.MediaItem
import com.rexomi.tv.components.controls.SpotlightLoader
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
    val useCompactHeader = compactHeader && LocalConfiguration.current.screenWidthDp < 700
    LaunchedEffect(selectedTab, focusSelectedTab) {
        if (focusSelectedTab) selectedRequester?.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RexomiColors.Background)
            .padding(horizontal = 40.dp, vertical = 22.dp),
    ) {
        if (useCompactHeader) {
            Row(
                modifier = Modifier.fillMaxWidth().height(42.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text("Rexomi", color = RexomiColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                var profileFocused by remember { mutableStateOf(false) }
                val activeProfile = RexomiProfiles.activeProfile
                Row(
                    modifier = Modifier
                        .focusRequester(focusRequesters.getValue("Profile"))
                        .focusProperties {
                            left = focusRequesters.getValue(tabs.last().first)
                            right = focusRequesters.getValue("Profile")
                            if (contentEntryFocusRequester != null) down = contentEntryFocusRequester
                        }
                        .onFocusChanged {
                            profileFocused = it.isFocused
                            if (it.isFocused) onNavigate(ScreenRoutes.Profile)
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (profileFocused) RexomiColors.Accent else RexomiColors.Surface1)
                        .then(if (profileFocused) Modifier.border(2.dp, RexomiColors.FocusRing, RoundedCornerShape(24.dp)) else Modifier)
                        .clickable { onNavigate(ScreenRoutes.Profile) }
                        .focusable(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier.size(28.dp).background(RexomiColors.Surface1, CircleShape),
                        contentAlignment = androidx.compose.ui.Alignment.Center,
                    ) {
                        ProfileAvatar(activeProfile.avatarStyle, activeProfile.avatarSeed, Modifier.size(28.dp).clip(CircleShape))
                    }
                    Text(
                        activeProfile.name,
                        color = if (profileFocused) RexomiColors.Background else RexomiColors.Text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                tabs.forEachIndexed { index, (label, route) ->
                    val active = label == selectedTab
                    var focused by remember { mutableStateOf(false) }
                    val shape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .focusRequester(focusRequesters.getValue(label))
                            .focusProperties {
                                left = focusRequesters.getValue(if (index == 0) label else tabs[index - 1].first)
                                right = focusRequesters.getValue(if (index == tabs.lastIndex) "Profile" else tabs[index + 1].first)
                                val entryFocus = tabContentFocusRequesters[label]
                                    ?: if (label == selectedTab) contentEntryFocusRequester else null
                                if (entryFocus != null) down = entryFocus
                            }
                            .onFocusChanged {
                                focused = it.isFocused
                                if (it.isFocused && !active) onNavigate(route)
                            }
                            .clip(shape)
                            .background(if (active || focused) RexomiColors.Accent else Color.Transparent)
                            .then(if (focused) Modifier.border(2.dp, RexomiColors.FocusRing, shape) else Modifier)
                            .clickable { onNavigate(route) }
                            .onKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                                val destinationIndex = when (event.key) {
                                    Key.DirectionLeft -> index - 1
                                    Key.DirectionRight -> index + 1
                                    else -> return@onKeyEvent false
                                }
                                if (destinationIndex !in tabs.indices) return@onKeyEvent false

                                val destinationLabel = tabs[destinationIndex].first
                                focusRequesters.getValue(destinationLabel).requestFocus()
                                true
                            }
                            .focusable()
                            .padding(horizontal = 15.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = label,
                            color = if (active || focused) RexomiColors.Background else RexomiColors.Text,
                            fontSize = 13.sp,
                            fontWeight = if (active || focused) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
        } else Row(
            modifier = Modifier.fillMaxWidth().height(42.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Rexomi",
                modifier = Modifier.padding(top = 10.dp),
                color = RexomiColors.Accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier
                    .background(RexomiColors.Surface1)
                    .clip(CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                tabs.forEachIndexed { index, (label, route) ->
                    val active = label == selectedTab
                    var focused by remember { mutableStateOf(false) }
                    val shape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .focusRequester(focusRequesters.getValue(label))
                            .focusProperties {
                                left = focusRequesters.getValue(if (index == 0) label else tabs[index - 1].first)
                                right = focusRequesters.getValue(if (index == tabs.lastIndex) "Profile" else tabs[index + 1].first)
                                val entryFocus = tabContentFocusRequesters[label]
                                    ?: if (label == selectedTab) contentEntryFocusRequester else null
                                if (entryFocus != null) down = entryFocus
                            }
                            .onFocusChanged {
                                focused = it.isFocused
                                if (it.isFocused && !active) onNavigate(route)
                            }
                            .clip(shape)
                            .background(if (active || focused) RexomiColors.Accent else Color.Transparent)
                            .then(if (focused) Modifier.border(2.dp, RexomiColors.FocusRing, shape) else Modifier)
                            .clickable { onNavigate(route) }
                            .onKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                                val destinationIndex = when (event.key) {
                                    Key.DirectionLeft -> index - 1
                                    Key.DirectionRight -> index + 1
                                    else -> return@onKeyEvent false
                                }
                                if (destinationIndex !in tabs.indices) return@onKeyEvent false

                                val destinationLabel = tabs[destinationIndex].first
                                focusRequesters.getValue(destinationLabel).requestFocus()
                                true
                            }
                            .focusable()
                            .padding(horizontal = 15.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = label,
                            color = if (active || focused) RexomiColors.Background else RexomiColors.Text,
                            fontSize = 13.sp,
                            fontWeight = if (active || focused) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
            var profileFocused by remember { mutableStateOf(false) }
            val activeProfile = RexomiProfiles.activeProfile
            Row(
                modifier = Modifier
                    .focusRequester(focusRequesters.getValue("Profile"))
                    .focusProperties {
                        left = focusRequesters.getValue(tabs.last().first)
                        right = focusRequesters.getValue("Profile")
                        if (contentEntryFocusRequester != null) down = contentEntryFocusRequester
                    }
                    .onFocusChanged {
                        profileFocused = it.isFocused
                        if (it.isFocused) onNavigate(ScreenRoutes.Profile)
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (profileFocused) RexomiColors.Accent else RexomiColors.Surface1)
                    .then(if (profileFocused) Modifier.border(2.dp, RexomiColors.FocusRing, RoundedCornerShape(24.dp)) else Modifier)
                    .clickable { onNavigate(ScreenRoutes.Profile) }
                    .focusable(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier.size(28.dp).background(RexomiColors.Surface1, CircleShape),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    ProfileAvatar(activeProfile.avatarStyle, activeProfile.avatarSeed, Modifier.size(28.dp).clip(CircleShape))
                }
                Text(
                    activeProfile.name,
                    color = if (profileFocused) RexomiColors.Background else RexomiColors.Text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .focusProperties {
                    if (selectedRequester != null) up = selectedRequester
                },
        ) {
            content(selectedRequester)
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(RexomiColors.Surface1)
            .then(if (selected) Modifier.border(2.dp, RexomiColors.Text, RoundedCornerShape(10.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(name, color = RexomiColors.Text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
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
