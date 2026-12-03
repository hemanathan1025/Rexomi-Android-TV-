package com.rexomi.tv.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.StaticPill

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    BrowseFrame(selectedTab = "Home", onNavigate = onNavigate) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1.1f)) {
                Text("01", color = RexomiColors.Surface2, fontSize = 68.sp, fontWeight = FontWeight.Black)
                Text("Featured Title", color = RexomiColors.Text, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("2026  •  Sci-Fi  •  2h 04m  •  ★ 8.6", color = RexomiColors.Primary, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text("A journey beyond the stars begins here.", color = RexomiColors.Primary, fontSize = 14.sp)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StaticPill("▶  Play", selected = true)
                    StaticPill("+  My List")
                }
            }
            Row(
                modifier = Modifier.weight(1f).height(230.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((100 + index * 24).dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF344238), Color(0xFF111315)),
                                ),
                                RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
                            ),
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ContinueWatching()
    }
}

@Composable
private fun ContinueWatching() {
    Column {
        Text("Continue watching", color = RexomiColors.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { index ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .background(RexomiColors.Surface1, RoundedCornerShape(12.dp))
                        .padding(9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(end = 9.dp)
                            .background(RexomiColors.Surface2, RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                    ) {
                        Text("▶", color = RexomiColors.Text, fontSize = 10.sp)
                    }
                    Column {
                        Text("Title ${index + 1}", color = RexomiColors.Text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("S1  E${index + 1}  •  24 min left", color = RexomiColors.Primary, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}
