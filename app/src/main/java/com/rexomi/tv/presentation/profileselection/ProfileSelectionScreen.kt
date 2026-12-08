package com.rexomi.tv.presentation.profileselection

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.core.profile.RexomiProfile
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.components.profile.ProfileAvatar
import kotlinx.coroutines.launch

@Composable
fun ProfileSelectionScreen(
    onSelectProfile: (String) -> Unit = {},
    onAddProfile: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val firstProfile = remember { FocusRequester() }
    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { firstProfile.requestFocus() }
    DisposableEffect(lifecycleOwner, firstProfile) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) firstProfile.requestFocus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    TvPage {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            TvTopBar(title = "Rexomi", onBack = onBack)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Who’s watching?", color = RexomiColors.Text, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(34.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(26.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    itemsIndexed(RexomiProfiles.profiles, key = { _, profile -> profile.name }) { index, profile ->
                        ProfileCard(
                            profile = profile,
                            selected = profile == RexomiProfiles.activeProfile,
                            focusRequester = if (index == 0) firstProfile else null,
                        ) {
                            scope.launch {
                                RexomiProfiles.select(appContext, profile)
                                onSelectProfile(profile.name)
                            }
                        }
                    }
                    item { ProfileCard(label = "Add profile", isAdd = true) { onAddProfile() } }
                }
            }
            Text("Press OK to select a profile", Modifier.align(Alignment.CenterHorizontally), color = RexomiColors.Primary, fontSize = 14.sp)
        }
    }
}

@Composable
private fun ProfileCard(
    profile: RexomiProfile? = null,
    label: String = profile?.name ?: "Add profile",
    isAdd: Boolean = false,
    selected: Boolean = false,
    avatarIndex: Int = profile?.avatarIndex ?: 0,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(22.dp)
    Column(Modifier.width(160.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged { focused = it.isFocused }
                .size(width = 150.dp, height = 210.dp)
                .then(
                    if (isAdd) Modifier.background(RexomiColors.Surface1, shape)
                    else Modifier.background(
                        Brush.verticalGradient(listOf(RexomiProfiles.avatarColor(avatarIndex), Color(0xFF17191A))),
                        shape,
                    ),
                )
                .then(
                    when {
                        focused -> Modifier.border(3.dp, RexomiColors.FocusRing, shape)
                        selected -> Modifier.border(3.dp, RexomiColors.Accent, shape)
                        else -> Modifier
                    },
                )
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown &&
                        (event.key == Key.Enter || event.key == Key.DirectionCenter)
                    ) {
                        onClick()
                        true
                    } else false
                }
                .clickable(onClick = onClick)
                .focusable(),
            contentAlignment = Alignment.Center,
        ) {
            if (isAdd) {
                Text("+", color = RexomiColors.Text, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            } else {
                ProfileAvatar(
                    avatarIndex = avatarIndex,
                    profileName = profile?.name.orEmpty(),
                    modifier = Modifier.size(138.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            label,
            color = when { focused -> RexomiColors.Accent; selected -> RexomiColors.Accent; else -> RexomiColors.Text },
            fontSize = 17.sp,
            fontWeight = if (focused || selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
