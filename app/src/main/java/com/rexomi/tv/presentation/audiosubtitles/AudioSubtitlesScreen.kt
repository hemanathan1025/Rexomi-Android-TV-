package com.rexomi.tv.presentation.audiosubtitles

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvTopBar

@Composable
fun AudioSubtitlesScreen(onBack: () -> Unit = {}) {
    val firstFocus = remember { FocusRequester() }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { firstFocus.requestFocus() }
    TvPage {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            TvTopBar(title = "Audio & subtitles", onBack = onBack)
            Spacer(Modifier.height(18.dp))
            Text(
                "Available audio and subtitle tracks depend on the video. Start playback and choose Audio or Subtitles from the player controls.",
                fontSize = 18.sp,
                lineHeight = 25.sp,
            )
            Spacer(Modifier.height(22.dp))
            TvActionButton("Back", selected = true, focusRequester = firstFocus, onClick = onBack)
        }
    }
}
