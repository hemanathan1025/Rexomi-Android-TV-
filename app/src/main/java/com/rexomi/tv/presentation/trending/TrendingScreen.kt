package com.rexomi.tv.presentation.trending

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.PosterRail
import com.rexomi.tv.presentation.browse.StaticPill

@Composable
fun TrendingScreen(onNavigate: (String) -> Unit) {
    BrowseFrame(selectedTab = "Home", onNavigate = onNavigate) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StaticPill("Trending", selected = true)
                StaticPill("This Week")
            }
            PosterRail("Trending this week", posterHeight = 82.dp, selectedFirst = true)
            PosterRail("Latest Movies", posterHeight = 82.dp)
            PosterRail("Popular Movies", posterHeight = 82.dp)
        }
    }
}
