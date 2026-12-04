package com.rexomi.tv.presentation.profileselection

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text

private data class TVProfile(
    val id: Int,
    val name: String,
    val color: Color
)

private val profiles = listOf(
    TVProfile(1, "Profile 1", Color(0xFF91A995)),
    TVProfile(2, "Profile 2", Color(0xFF455D51)),
    TVProfile(3, "Profile 3", Color(0xFF777B68))
)

@Composable
fun ProfileSelectionScreen(
    onProfileSelected: (String) -> Unit = {},
    onAddProfileClick: () -> Unit = {}
) {
    val firstProfileFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        firstProfileFocus.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080A09)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Who's watching?",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                profiles.forEachIndexed { index, profile ->

                    ProfileCard(
                        profile = profile,
                        modifier = if (index == 0) {
                            Modifier.focusRequester(firstProfileFocus)
                        } else {
                            Modifier
                        },
                        onClick = {
                            onProfileSelected(profile.name)
                        }
                    )
                }

                AddProfileCard(
                    onClick = onAddProfileClick
                )
            }

            Spacer(modifier = Modifier.height(42.dp))

            Text(
                text = "Use your remote to select a profile",
                color = Color(0xFF777D78),
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun ProfileCard(
    profile: TVProfile,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val cardShape = RoundedCornerShape(24.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = modifier
                .width(112.dp)
                .height(158.dp)
                .onFocusChanged {
                    isFocused = it.isFocused
                }
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            profile.color,
                            profile.color.copy(alpha = 0.35f),
                            Color(0xFF111512)
                        )
                    )
                )
                .border(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = if (isFocused) {
                        Color(0xFFB5D0B7)
                    } else {
                        Color(0xFF303A33)
                    },
                    shape = cardShape
                )
                .clickable(onClick = onClick)
                .focusable(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD5DED4).copy(alpha = 0.75f))
                )

                Spacer(modifier = Modifier.height(7.dp))

                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(62.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = 38.dp,
                                topEnd = 38.dp
                            )
                        )
                        .background(Color(0xFFD5DED4).copy(alpha = 0.75f))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = profile.name,
            color = if (isFocused) Color(0xFFB5D0B7) else Color.White,
            fontSize = 13.sp,
            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun AddProfileCard(
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val cardShape = RoundedCornerShape(24.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(112.dp)
                .height(158.dp)
                .onFocusChanged {
                    isFocused = it.isFocused
                }
                .clip(cardShape)
                .background(Color(0xFF101310))
                .border(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = if (isFocused) {
                        Color(0xFFB5D0B7)
                    } else {
                        Color(0xFF303A33)
                    },
                    shape = cardShape
                )
                .clickable(onClick = onClick)
                .focusable(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                color = if (isFocused) Color(0xFFB5D0B7) else Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Light
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Add Profile",
            color = if (isFocused) Color(0xFFB5D0B7) else Color.White,
            fontSize = 13.sp
        )
    }
}