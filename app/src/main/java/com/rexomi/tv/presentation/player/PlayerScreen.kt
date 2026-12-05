package com.rexomi.tv.presentation.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun PlayerScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    var playing by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(12) }
    var fullscreen by remember { mutableStateOf(false) }
    val backFocus = remember { FocusRequester() }
    val playFocus = remember { FocusRequester() }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { backFocus.requestFocus() }
    TvPage {
        Column(Modifier.fillMaxSize().background(RexomiColors.Background), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                TvActionButton("‹  Back", selected = true, focusRequester = backFocus, onClick = onBack)
                if (!fullscreen) {
                    Column {
                        Text("TV Show Title", color = RexomiColors.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("S1 E1  •  Episode title", color = RexomiColors.Primary, fontSize = 15.sp)
                        Text("Preview player UI · no video source connected", color = RexomiColors.Primary, fontSize = 13.sp)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f).padding(vertical = 12.dp).background(RexomiColors.Surface1, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                Text("▶", color = RexomiColors.Accent, fontSize = 68.sp)
            }
            if (!fullscreen) {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("0:${seconds.toString().padStart(2, '0')}", color = RexomiColors.Primary, fontSize = 13.sp)
                        Text("0:30", color = RexomiColors.Primary, fontSize = 13.sp)
                    }
                    Box(Modifier.fillMaxWidth().height(7.dp).background(RexomiColors.Surface2, RoundedCornerShape(8.dp))) {
                        Box(Modifier.fillMaxWidth(seconds / 30f).height(7.dp).background(RexomiColors.Accent, RoundedCornerShape(8.dp)))
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TvActionButton("« 10s") { seconds = (seconds - 10).coerceAtLeast(0) }
                            TvActionButton(if (playing) "Pause" else "Play", selected = true, focusRequester = playFocus) { playing = !playing }
                            TvActionButton("10s »") { seconds = (seconds + 10).coerceAtMost(30) }
                            TvActionButton("Audio") { onNavigate(ScreenRoutes.AudioSubtitles) }
                            TvActionButton("Subtitles") { onNavigate(ScreenRoutes.AudioSubtitles) }
                            TvActionButton(if (fullscreen) "Exit full" else "Fullscreen") { fullscreen = !fullscreen }
                        }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    TvActionButton(if (playing) "Pause" else "Play", selected = true, focusRequester = playFocus) { playing = !playing }
                    TvActionButton("Exit fullscreen") { fullscreen = false }
                }
            }
        }
    }
}
