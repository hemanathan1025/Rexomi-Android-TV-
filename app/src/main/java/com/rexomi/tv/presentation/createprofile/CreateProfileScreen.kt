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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import com.rexomi.tv.core.profile.ProfileAvatar
import com.rexomi.tv.core.profile.RexomiProfile
import com.rexomi.tv.core.profile.RexomiProfiles
import com.rexomi.tv.core.theme.RexomiColors
import kotlinx.coroutines.launch

private val avatarCategories = listOf("cats", "dogs", "bears")

@Composable
fun CreateProfileScreen(
    profile: RexomiProfile? = null,
    onComplete: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val initialName = profile?.name.orEmpty()
    val initialStyle = profile?.avatarStyle ?: "cats"
    val initialSeed = profile?.avatarSeed ?: "$initialStyle-1"
    var name by remember(profile?.name) { mutableStateOf(initialName) }
    var avatarStyle by remember(profile?.name) { mutableStateOf(initialStyle) }
    var avatarSeed by remember(profile?.name) { mutableStateOf(initialSeed) }
    var selectedVariation by remember(profile?.name) { mutableIntStateOf(0) }
    var nameFocused by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    val nameFocus = remember { FocusRequester() }
    val categoryFocus = remember { FocusRequester() }
    val avatarFocus = remember { FocusRequester() }
    val saveFocus = remember { FocusRequester() }
    val appContext = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val avatarSeeds = remember(avatarStyle, initialStyle, initialSeed) {
        (if (avatarStyle == initialStyle) listOf(initialSeed) else emptyList())
            .plus((1..10).map { "$avatarStyle-$it" })
            .distinct()
    }

    BackHandler(onBack = onBack)
    LaunchedEffect(profile?.name) { nameFocus.requestFocus() }

    TvPage {
        Column(Modifier.fillMaxSize().padding(bottom = 4.dp)) {
            TvTopBar(title = if (profile == null) "Create profile" else "Edit profile", onBack = onBack)
            Column(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = 90.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(if (profile == null) "Create profile" else "Edit profile", color = RexomiColors.Text, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Text("Profile name", color = RexomiColors.Primary, fontSize = 15.sp)
                    Spacer(Modifier.height(7.dp))
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it.take(24); nameError = null },
                        modifier = Modifier.fillMaxWidth()
                            .background(RexomiColors.Surface1, RoundedCornerShape(12.dp))
                            .then(if (nameFocused) Modifier.border(2.dp, RexomiColors.Accent, RoundedCornerShape(12.dp)) else Modifier)
                            .focusRequester(nameFocus)
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                                    categoryFocus.requestFocus()
                                    true
                                } else false
                            }
                            .focusProperties { down = categoryFocus }
                            .onFocusChanged { nameFocused = it.isFocused }
                            .padding(horizontal = 18.dp, vertical = 13.dp),
                        singleLine = true,
                        textStyle = TextStyle(color = RexomiColors.Text, fontSize = 19.sp),
                        decorationBox = { innerTextField ->
                            if (name.isBlank()) Text("Enter a name", color = RexomiColors.Primary, fontSize = 19.sp)
                            innerTextField()
                        },
                    )
                    if (nameError != null) {
                        Spacer(Modifier.height(5.dp))
                        Text(nameError!!, color = RexomiColors.Error, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(36.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Choose an avatar", color = RexomiColors.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(9.dp))
                            Row(
                                Modifier.fillMaxWidth().focusGroup()
                                    .onPreviewKeyEvent { event ->
                                        if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                                            avatarFocus.requestFocus()
                                            true
                                        } else false
                                    },
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                avatarCategories.forEachIndexed { index, category ->
                                    TvActionButton(
                                        text = category.replaceFirstChar { it.uppercase() },
                                        selected = avatarStyle == category,
                                        compact = true,
                                        modifier = Modifier
                                            .then(if (index == 0) Modifier.focusRequester(categoryFocus) else Modifier)
                                            .focusProperties {
                                                down = avatarFocus
                                                up = nameFocus
                                            },
                                    ) {
                                        avatarStyle = category
                                        selectedVariation = 0
                                        avatarSeed = "$category-1"
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                Modifier.fillMaxWidth().focusGroup()
                                    .onPreviewKeyEvent { event ->
                                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                        when (event.key) {
                                            Key.DirectionDown -> { saveFocus.requestFocus(); true }
                                            Key.DirectionUp -> { categoryFocus.requestFocus(); true }
                                            else -> false
                                        }
                                    },
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                itemsIndexed(avatarSeeds) { index, seed ->
                                    var focused by remember(seed) { mutableStateOf(false) }
                                    Box(
                                        Modifier
                                            .then(if (index == 0) Modifier.focusRequester(avatarFocus) else Modifier)
                                            .size(70.dp)
                                            .clip(CircleShape)
                                            .background(RexomiColors.Surface1)
                                            .then(
                                                when {
                                                    focused -> Modifier.border(3.dp, RexomiColors.FocusRing, CircleShape)
                                                    index == selectedVariation -> Modifier.border(3.dp, RexomiColors.Accent, CircleShape)
                                                    else -> Modifier.border(1.dp, RexomiColors.Surface2, CircleShape)
                                                },
                                            )
                                            .onFocusChanged { focused = it.isFocused }
                                            .clickable { selectedVariation = index; avatarSeed = seed }
                                            .focusable(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ProfileAvatar(avatarStyle, seed, Modifier.fillMaxSize().clip(CircleShape))
                                    }
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Preview", color = RexomiColors.Primary, fontSize = 14.sp)
                            Spacer(Modifier.height(8.dp))
                            Box(
                                Modifier.size(126.dp).clip(CircleShape).background(RexomiColors.Surface1)
                                    .border(2.dp, RexomiColors.Accent, CircleShape),
                            ) {
                                ProfileAvatar(avatarStyle, avatarSeed, Modifier.fillMaxSize().clip(CircleShape))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(name.ifBlank { "Your profile" }, color = RexomiColors.Text, fontSize = 14.sp, maxLines = 1)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    TvActionButton(
                        text = if (profile == null) "Save profile" else "Save changes",
                        modifier = Modifier.focusProperties { up = avatarFocus },
                        selected = true,
                        focusRequester = saveFocus,
                    ) {
                        if (name.isBlank()) nameError = "Enter a name before saving."
                        else {
                            scope.launch {
                                val saved = if (profile == null) {
                                    RexomiProfiles.add(appContext, name, avatarStyle, avatarSeed)
                                } else {
                                    RexomiProfiles.update(appContext, profile, name, avatarStyle, avatarSeed)
                                }
                                if (saved == null) nameError = "A profile with this name already exists."
                                else onComplete()
                            }
                        }
                    }
                    TvActionButton(
                        "Cancel",
                        modifier = Modifier.focusProperties { up = avatarFocus },
                        onClick = onBack,
                    )
                }
            }
        }
    }
}
