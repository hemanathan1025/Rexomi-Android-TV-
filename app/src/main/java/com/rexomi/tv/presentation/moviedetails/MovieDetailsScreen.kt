
package com.rexomi.tv.presentation.moviedetails

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvPosterCard
import com.rexomi.tv.components.controls.TvSectionTitle
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.core.profile.RexomiProfiles
import kotlinx.coroutines.launch

@Composable
fun MovieDetailsScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    val playFocus = FocusRequester()
    var inMyList by remember { mutableStateOf(RexomiProfiles.isSaved("Movie Title")) }
    val appContext = LocalContext.current.applicationContext
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { playFocus.requestFocus() }
    TvPage {
        Column(Modifier.fillMaxSize()) {
            TvTopBar(onBack = onBack)
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(38.dp)) {
                Box(Modifier.size(width = 252.dp, height = 335.dp).background(Brush.verticalGradient(listOf(Color(0xFF617663), Color(0xFF242B26), RexomiColors.Surface1)), RoundedCornerShape(30.dp)), contentAlignment = Alignment.Center) {
                    Text("R", color = Color.White.copy(alpha = 0.18f), fontSize = 112.sp, fontWeight = FontWeight.Black)
                }
                Column(Modifier.weight(1f).padding(top = 12.dp)) {
                    Text("FEATURED FILM", color = RexomiColors.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Movie Title", color = RexomiColors.Text, fontSize = 40.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(8.dp))
                    Text("ACTION  •  SCI-FI     ★ 7.9  •  2026  •  2h 04m  •  PG-13", color = RexomiColors.Primary, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("A lone explorer discovers a signal beyond the edge of known space, and the journey home becomes a choice that could change everything.", color = RexomiColors.Primary, fontSize = 17.sp, lineHeight = 25.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvActionButton("▶  Play", selected = true, focusRequester = playFocus) { onNavigate("player") }
                        TvActionButton(if (inMyList) "✓  Added to My List" else "＋  My List") {
                            scope.launch {
                                inMyList = RexomiProfiles.toggleSavedTitle(appContext, "Movie Title")
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    TvSectionTitle("Cast")
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        listOf("Actor One", "Actor Two", "Actor Three", "Actor Four", "Actor Five").forEach { actor ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(54.dp).background(RexomiColors.Surface2, RoundedCornerShape(50)))
                                Text(actor, color = RexomiColors.Primary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            TvSectionTitle("More Like This")
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(listOf("Distant Signal", "Night Orbit", "The Passage", "New Horizon", "Deep Space", "Afterlight")) { title ->
                    TvPosterCard(title) { }
                }
            }
        }
    }
}
