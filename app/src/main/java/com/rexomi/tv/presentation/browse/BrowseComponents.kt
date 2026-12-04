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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.tv.material3.Text
import com.rexomi.tv.core.navigation.ScreenRoutes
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
    onTabSelected: ((String) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RexomiColors.Background)
            .padding(horizontal = 40.dp, vertical = 22.dp)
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
                    .clip(CircleShape)
                    .background(RexomiColors.Surface1)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                tabs.forEach { (label, route) ->
                    val active = label == selectedTab
                    Text(
                        text = label,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) RexomiColors.Accent else Color.Transparent)
                            .clickable {
                                if (onTabSelected == null) onNavigate(route) else onTabSelected(label)
                            }
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        color = if (active) RexomiColors.Background else RexomiColors.Text,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .size(20.dp)
                    .background(RexomiColors.Primary, CircleShape),
            )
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
                var focused by remember { mutableStateOf(false) }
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
                            .onFocusChanged { focused = it.isFocused }
                            .focusable()
                            .then(
                                if (focused || (selectedFirst && index == 0)) {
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
