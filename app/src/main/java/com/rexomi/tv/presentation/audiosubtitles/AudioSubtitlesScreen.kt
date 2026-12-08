package com.rexomi.tv.presentation.audiosubtitles

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun AudioSubtitlesScreen(onBack: () -> Unit = {}) {
    var audio by remember { mutableStateOf("Track 1 (default)") }
    var subtitles by remember { mutableStateOf("Off") }
    val firstFocus = remember { FocusRequester() }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { firstFocus.requestFocus() }
    TvPage {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Column(Modifier.background(RexomiColors.Surface1, RoundedCornerShape(22.dp)).padding(30.dp)) {
                TvTopBar(title = "Playback settings", onBack = onBack)
                Text("Audio", color = RexomiColors.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                listOf("Track 1 (default)", "Track 2 · Commentary").forEachIndexed { index, track ->
                    TvChoice(track, audio == track, focusRequester = if (index == 0) firstFocus else null) { audio = track }
                    Spacer(Modifier.height(7.dp))
                }
                Text("Only tracks present in the media are listed", color = RexomiColors.Primary, fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
                Text("Subtitles", color = RexomiColors.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                listOf("Off", "English", "English · CC").forEach { language ->
                    TvChoice(language, subtitles == language) { subtitles = language }
                    Spacer(Modifier.height(7.dp))
                }
                Spacer(Modifier.height(15.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvActionButton("Apply", selected = true, onClick = onBack)
                    TvActionButton("Cancel", onClick = onBack)
                }
            }
        }
    }
}
