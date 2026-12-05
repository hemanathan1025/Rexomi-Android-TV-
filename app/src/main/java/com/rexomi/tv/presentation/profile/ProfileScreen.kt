package com.rexomi.tv.presentation.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.core.profile.RexomiProfile
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onMyList: () -> Unit,
    onAddProfile: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val firstProfile = remember { FocusRequester() }
    val activeProfile = RexomiProfiles.activeProfile
    val savedTitles = RexomiProfiles.savedTitles()
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { firstProfile.requestFocus() }

    TvPage {
        Column(Modifier.fillMaxSize()) {
            TvTopBar(title = "Profile", onBack = onBack)
            Text("Personal profile", color = RexomiColors.Primary, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(44.dp)) {
                Column(Modifier.weight(0.9f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        Box(
                            Modifier.size(102.dp)
                                .background(RexomiProfiles.avatarColor(activeProfile.avatarIndex), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                (activeProfile.avatarIndex + 1).toString(),
                                color = RexomiColors.Text,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column {
                            Text(activeProfile.name, color = RexomiColors.Text, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                            Text("Your Rexomi profile", color = RexomiColors.Primary, fontSize = 16.sp)
                        }
                    }

                    Spacer(Modifier.height(26.dp))
                    Text("My List · ${savedTitles.size} titles", color = RexomiColors.Text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    if (savedTitles.isEmpty()) {
                        Text("Your saved movies and shows will appear here.", color = RexomiColors.Primary, fontSize = 15.sp)
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(savedTitles.take(4)) { index, title ->
                                SavedTitlePreview(title = title, index = index, onClick = onMyList)
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvActionButton("View My List", selected = true, onClick = onMyList)
                        TvActionButton("Add profile", onClick = onAddProfile)
                    }
                }

                Column(Modifier.weight(1.1f)) {
                    Text("Switch profile", color = RexomiColors.Text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(18.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        itemsIndexed(RexomiProfiles.profiles, key = { _, profile -> profile.name }) { index, profile ->
                            ProfileSwitcherCard(
                                profile = profile,
                                selected = profile == activeProfile,
                                focusRequester = if (profile == activeProfile) firstProfile else null,
                            ) {
                                scope.launch { RexomiProfiles.select(context, profile) }
                            }
                        }
                        item { AddProfileCard(onAddProfile) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSwitcherCard(
    profile: RexomiProfile,
    selected: Boolean,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier.width(132.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .size(120.dp)
                .background(RexomiProfiles.avatarColor(profile.avatarIndex), shape)
                .then(
                    when {
                        focused -> Modifier.border(3.dp, RexomiColors.FocusRing, shape)
                        selected -> Modifier.border(3.dp, RexomiColors.Accent, shape)
                        else -> Modifier
                    },
                )
                .onFocusChanged { focused = it.isFocused }
                .clickable(onClick = onClick)
                .focusable(),
            contentAlignment = Alignment.Center,
        ) {
            Text((profile.avatarIndex + 1).toString(), color = RexomiColors.Text, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            profile.name,
            color = if (selected || focused) RexomiColors.Accent else RexomiColors.Text,
            fontSize = 14.sp,
            fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun AddProfileCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier.width(132.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(120.dp).background(RexomiColors.Surface1, shape).clickable(onClick = onClick).focusable(),
            contentAlignment = Alignment.Center,
        ) {
            Text("+", color = RexomiColors.Primary, fontSize = 40.sp)
        }
        Text("Add profile", color = RexomiColors.Text, fontSize = 14.sp)
    }
}

@Composable
private fun SavedTitlePreview(title: String, index: Int, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .clickable(onClick = onClick)
            .focusable(),
    ) {
        Box(
            Modifier.size(width = 96.dp, height = 112.dp)
                .background(RexomiProfiles.avatarColor(index), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("R", color = RexomiColors.Text.copy(alpha = 0.45f), fontSize = 38.sp, fontWeight = FontWeight.Black)
        }
        Text(title, Modifier.padding(top = 6.dp), color = RexomiColors.Primary, fontSize = 11.sp, maxLines = 1)
    }
}
