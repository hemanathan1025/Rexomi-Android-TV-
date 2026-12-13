package com.rexomi.tv.components.controls

import androidx.compose.runtime.Composable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun NavigationItem(
    icon: String,
    label: String,
    selected: Boolean,
    focused: Boolean,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
) {
    val labelAlpha = animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 140),
        label = "navigationLabelAlpha",
    )
    Box(modifier = modifier.fillMaxSize()) {
        Text(
            text = icon,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(28.dp),
            color = if (selected || focused) RexomiColors.Background else RexomiColors.Primary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = label,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 48.dp)
                .alpha(labelAlpha.value),
            color = if (selected || focused) RexomiColors.Background else RexomiColors.Text,
            fontSize = 14.sp,
            fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}
