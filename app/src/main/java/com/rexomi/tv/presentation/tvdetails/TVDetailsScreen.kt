package com.rexomi.tv.presentation.tvdetails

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvChoice
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvSectionTitle
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.core.profile.RexomiProfiles
import kotlinx.coroutines.launch

@Composable
fun TVDetailsScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    var season by remember { mutableIntStateOf(1) }
    var inMyList by remember { mutableStateOf(RexomiProfiles.isSaved("TV Show Title")) }
    val appContext = LocalContext.current.applicationContext
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val playFocus = remember { FocusRequester() }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { playFocus.requestFocus() }
    TvPage {
        Column(Modifier.fillMaxSize()) {
            TvTopBar(onBack = onBack)
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                Column(Modifier.weight(1f).padding(top = 18.dp)) {
                    Text("DRAMA  •  SCI-FI  •  3 SEASONS", color = RexomiColors.Accent, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("TV Show Title", color = RexomiColors.Text, fontSize = 42.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Black)
                    Spacer(Modifier.height(8.dp))
                    Text("★ 8.4  •  2026  •  TV-14", color = RexomiColors.Primary, fontSize = 15.sp)
                    Spacer(Modifier.height(14.dp))
                    Text("A close-knit crew works together to uncover the truth behind a mysterious event that reshapes their world.", color = RexomiColors.Primary, fontSize = 17.sp, lineHeight = 25.sp)
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvActionButton("▶  Play Season 1", selected = true, focusRequester = playFocus) { onNavigate("player") }
                        TvActionButton(if (inMyList) "✓  Added to My List" else "＋  My List") {
                            scope.launch {
                                inMyList = RexomiProfiles.toggleSavedTitle(appContext, "TV Show Title", type = "Shows")
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    TvSectionTitle("Cast")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        listOf("Actor", "Character", "Actor", "Character", "Actor").forEach { name ->
                            Column {
                                Box(Modifier.background(RexomiColors.Surface2, RoundedCornerShape(50)).padding(18.dp))
                                Text(name, color = RexomiColors.Primary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Column(Modifier.weight(0.92f).background(RexomiColors.Surface1, RoundedCornerShape(22.dp)).padding(22.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { (1..3).forEach { n -> TvChoice("S$n", season == n) { season = n } } }
                    Spacer(Modifier.height(14.dp))
                    (1..5).forEach { episode ->
                        EpisodeRow(episode, "Episode title") { onNavigate("player") }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeRow(number: Int, title: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }
        .background(if (focused) RexomiColors.Surface2 else androidx.compose.ui.graphics.Color.Transparent, shape)
        .then(if (focused) Modifier.border(2.dp, RexomiColors.FocusRing, shape) else Modifier)
        .clickable(onClick = onClick).focusable().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(number.toString().padStart(2, '0'), color = RexomiColors.Accent, fontSize = 25.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Column(Modifier.weight(1f)) {
            Text(title, color = RexomiColors.Text, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            Text("42 min", color = RexomiColors.Primary, fontSize = 12.sp)
        }
        Box(Modifier.background(RexomiColors.Surface2, RoundedCornerShape(8.dp)).padding(horizontal = 24.dp, vertical = 16.dp))
    }
}
