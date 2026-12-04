package com.rexomi.tv.presentation.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors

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
    content: @Composable ColumnScope.() -> Unit,
) {
    val focusRequesters = remember {
        (tabs.map { it.first } + "Profile").associateWith { FocusRequester() }
    }
    val selectedRequester = focusRequesters[selectedTab]
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(selectedTab, focusSelectedTab) {
        if (focusSelectedTab) selectedRequester?.requestFocus()
    }
    DisposableEffect(lifecycleOwner, selectedRequester, focusSelectedTab) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && focusSelectedTab) selectedRequester?.requestFocus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RexomiColors.Background)
            .padding(horizontal = 40.dp, vertical = 22.dp),
    ) {
        Row(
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
                            }
                            .onFocusChanged { focused = it.isFocused }
                            .clip(shape)
                            .background(if (active || focused) RexomiColors.Accent else Color.Transparent)
                            .then(if (focused) Modifier.border(2.dp, RexomiColors.FocusRing, shape) else Modifier)
                            .clickable { onNavigate(route) }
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
                    }
                    .onFocusChanged { profileFocused = it.isFocused }
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (profileFocused) RexomiColors.Accent else RexomiColors.Surface1)
                    .then(if (profileFocused) Modifier.border(2.dp, RexomiColors.FocusRing, RoundedCornerShape(24.dp)) else Modifier)
                    .clickable { onNavigate(ScreenRoutes.ProfileSelection) }
                    .focusable(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier.size(28.dp).background(RexomiProfiles.avatarColor(activeProfile.avatarIndex), CircleShape),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    Text((activeProfile.avatarIndex + 1).toString(), color = RexomiColors.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
        content()
    }
}

@Composable
internal fun PosterRail(
    title: String,
    count: Int = 9,
    posterHeight: Dp = 112.dp,
    selectedFirst: Boolean = false,
) {
    Column {
        Text(title, color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(count) { index ->
                Column(modifier = Modifier.weight(1f)) {
                    val shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 3.dp, bottomStart = 3.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(posterHeight)
                            .clip(shape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        if (index % 2 == 0) Color(0xFF344238) else Color(0xFF29362E),
                                        Color(0xFF151719),
                                    ),
                                ),
                            )
                            .then(
                                if (selectedFirst && index == 0) {
                                    Modifier.border(2.dp, RexomiColors.Text, shape)
                                } else {
                                    Modifier
                                },
                            ),
                    )
                    Text(
                        text = "T${index + 1}",
                        modifier = Modifier.padding(top = 4.dp),
                        color = RexomiColors.Primary,
                        fontSize = 9.sp,
                    )
                }
            }
        }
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
    onClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) RexomiColors.Accent else RexomiColors.Surface1)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
    ) {
        Text(
            text = text,
            color = if (selected) RexomiColors.Background else RexomiColors.Text,
            fontSize = 11.sp,
        )
    }
}
