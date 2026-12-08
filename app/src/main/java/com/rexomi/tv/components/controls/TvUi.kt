package com.rexomi.tv.components.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.rexomi.tv.components.profile.ProfileAvatar
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun TvPage(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize()
            .background(RexomiColors.Background)
            .padding(horizontal = 52.dp, vertical = 30.dp),
    ) { content() }
}

@Composable
fun TvTopBar(title: String = "Rexomi", onBack: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            if (onBack != null) TvActionButton("‹  Back", onClick = onBack, compact = true)
            Text(title, color = RexomiColors.Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        val profile = RexomiProfiles.activeProfile
        ProfileAvatar(
            avatarIndex = profile.avatarIndex,
            profileName = profile.name,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
fun TvActionButton(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    compact: Boolean = false,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(if (selected) RexomiColors.Accent else RexomiColors.Surface1)
            .then(if (focused) Modifier.border(3.dp, RexomiColors.FocusRing, shape) else Modifier)
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = if (compact) 16.dp else 22.dp, vertical = if (compact) 8.dp else 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) RexomiColors.Background else RexomiColors.Text, fontSize = if (compact) 13.sp else 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun TvChoice(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(if (selected) RexomiColors.Accent else RexomiColors.Surface1)
            .then(if (focused) Modifier.border(3.dp, RexomiColors.FocusRing, shape) else Modifier)
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) RexomiColors.Background else RexomiColors.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TvPosterCard(
    title: String,
    modifier: Modifier = Modifier,
    posterUrl: String? = null,
    posterHeight: Dp = 174.dp,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp, bottomStart = 5.dp, bottomEnd = 5.dp)
    Column(modifier.width(126.dp)) {
        Box(
            Modifier
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged { focused = it.isFocused }
                .size(width = 126.dp, height = posterHeight)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF526652), Color(0xFF252D28), RexomiColors.Surface1)))
                .then(if (focused) Modifier.border(3.dp, RexomiColors.FocusRing, shape) else Modifier)
                .clickable(onClick = onClick)
                .focusable(),
            contentAlignment = Alignment.Center,
        ) {
            if (!posterUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("R", color = Color.White.copy(alpha = 0.12f), fontSize = 54.sp, fontWeight = FontWeight.Black)
            }
        }
        Text(title, Modifier.padding(top = 7.dp), color = RexomiColors.Primary, fontSize = 13.sp, maxLines = 1)
    }
}

@Composable
fun TvSectionTitle(text: String) {
    Text(text, color = RexomiColors.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
}
