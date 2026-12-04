package com.rexomi.tv.presentation.mylist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill

@Composable
fun MyListScreen(onNavigate: (String) -> Unit) {
    BrowseFrame(selectedTab = "My List", onNavigate = onNavigate) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text("My List", color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("Films  •  Series", color = RexomiColors.Primary, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StaticPill("All", selected = true)
                StaticPill("Movies")
                StaticPill("Shows")
            }
            Spacer(Modifier.height(18.dp))
            PosterRail("Saved for later", count = 8, posterHeight = 150.dp, selectedFirst = true)
        }
    }
}
