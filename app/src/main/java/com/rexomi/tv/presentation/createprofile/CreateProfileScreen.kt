package com.rexomi.tv.presentation.createprofile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.components.profile.ProfileAvatar
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.core.profile.RexomiProfiles
import kotlinx.coroutines.launch

@Composable
fun CreateProfileScreen(onComplete: () -> Unit = {}, onBack: () -> Unit = {}) {
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableIntStateOf(0) }
    var nameFocused by remember { mutableStateOf(false) }
    var avatarRowFocused by remember { mutableStateOf(false) }
    var saveFocused by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    val nameFocus = remember { FocusRequester() }
    val avatarFocus = remember { FocusRequester() }
    val saveFocus = remember { FocusRequester() }
    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { nameFocus.requestFocus() }

    TvPage {
        Column(
            Modifier.fillMaxSize().focusGroup().onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when {
                    event.key == Key.DirectionDown && nameFocused -> {
                        avatarFocus.requestFocus()
                        true
                    }
                    event.key == Key.DirectionDown && avatarRowFocused -> {
                        saveFocus.requestFocus()
                        true
                    }
                    event.key == Key.DirectionUp && saveFocused -> {
                        avatarFocus.requestFocus()
                        true
                    }
                    else -> false
                }
            },
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            TvTopBar(title = "Create profile", onBack = onBack)
            Column(Modifier.fillMaxWidth().padding(horizontal = 120.dp)) {
                Text("Create profile", color = RexomiColors.Text, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(24.dp))
                Text("Profile name", color = RexomiColors.Primary, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                BasicTextField(
                    value = name,
                    onValueChange = { name = it.take(24); nameError = null },
                    modifier = Modifier.fillMaxWidth().background(RexomiColors.Surface1, RoundedCornerShape(12.dp))
                        .then(if (nameFocused) Modifier.border(2.dp, RexomiColors.Accent, RoundedCornerShape(12.dp)) else Modifier)
                        .focusRequester(nameFocus)
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                                avatarFocus.requestFocus()
                                true
                            } else false
                        }
                        .focusProperties { down = avatarFocus }
                        .onFocusChanged { nameFocused = it.isFocused }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = RexomiColors.Text, fontSize = 20.sp),
                    decorationBox = { innerTextField ->
                        if (name.isBlank()) Text("Enter a name", color = RexomiColors.Primary, fontSize = 20.sp)
                        innerTextField()
                    },
                )
                if (nameError != null) {
                    Text(nameError!!, color = RexomiColors.Error, fontSize = 14.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text("Choose an avatar · Avatar ${avatar + 1} (${RexomiProfiles.avatarName(avatar)})", color = RexomiColors.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.onFocusChanged { avatarRowFocused = it.hasFocus },
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    (0..3).forEach { index ->
                        var focused by remember { mutableStateOf(false) }
                        Box(
                            Modifier
                                .then(if (index == 0) Modifier.focusRequester(avatarFocus) else Modifier)
                                .onFocusChanged { focused = it.isFocused }
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(RexomiProfiles.avatarColor(index))
                                .then(
                                    when {
                                        focused -> Modifier.border(4.dp, RexomiColors.FocusRing, CircleShape)
                                        avatar == index -> Modifier.border(3.dp, RexomiColors.Accent, CircleShape)
                                        else -> Modifier
                                    },
                                )
                                .clickable { avatar = index }
                                .focusable(),
                            contentAlignment = androidx.compose.ui.Alignment.Center,
                        ) {
                            ProfileAvatar(
                                avatarIndex = index,
                                profileName = name.ifBlank { RexomiProfiles.avatarName(index) },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvActionButton(
                        "Save profile",
                        modifier = Modifier
                            .onFocusChanged { saveFocused = it.isFocused }
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                                    avatarFocus.requestFocus()
                                    true
                                } else false
                            }
                            .focusProperties { up = avatarFocus },
                        selected = true,
                        focusRequester = saveFocus,
                    ) {
                        if (name.isBlank()) nameError = "Enter a name before saving."
                        else {
                            scope.launch {
                                val profile = RexomiProfiles.add(appContext, name, avatar)
                                if (profile == null) nameError = "A profile with this name already exists."
                                else onComplete()
                            }
                        }
                    }
                    TvActionButton("Cancel", onClick = onBack)
                }
            }
            Spacer(Modifier.height(1.dp))
        }
    }
}
