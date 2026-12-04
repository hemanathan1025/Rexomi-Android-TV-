package com.rexomi.tv.presentation.loading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame

@Composable
fun LoadingScreen(onNavigate: (String) -> Unit) {
    BrowseFrame(selectedTab = "Movies", onNavigate = onNavigate) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SkeletonBlock(170.dp, 72.dp)
                Spacer(Modifier.height(12.dp))
                SkeletonBlock(220.dp, 12.dp)
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(300.dp, 12.dp)
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(250.dp, 12.dp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(74.dp, 28.dp)
                    SkeletonBlock(74.dp, 28.dp)
                }
            }
            Row(
                modifier = Modifier.weight(1f).fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(3) { index ->
                    SkeletonBlock(
                        width = 90.dp,
                        height = (120 + index * 22).dp,
                        modifier = Modifier.weight(1f),
                        rounded = true,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) {
                SkeletonBlock(0.dp, 70.dp, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    rounded: Boolean = false,
) {
    Box(
        modifier = modifier
            .then(if (width > 0.dp) Modifier.width(width) else Modifier)
            .height(height)
            .background(
                RexomiColors.Surface1,
                if (rounded) RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp) else RoundedCornerShape(8.dp),
            ),
    )
}
