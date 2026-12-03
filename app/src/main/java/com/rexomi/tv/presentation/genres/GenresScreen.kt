package com.rexomi.tv.presentation.genres

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.core.theme.RexomiColors
import com.rexomi.tv.presentation.browse.BrowseFrame
import com.rexomi.tv.presentation.browse.GenreTile

@Composable
fun GenresScreen(onNavigate: (String) -> Unit) {
    BrowseFrame(selectedTab = "Movies", onNavigate = onNavigate) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            Text("Browse by genre", color = RexomiColors.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            listOf(
                "Action", "Comedy", "Drama", "Sci-Fi",
                "Horror", "Romance", "Thriller", "Animation",
                "Documentary", "Family", "Fantasy", "Crime",
            ).chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { genre ->
                        GenreTile(
                            name = genre,
                            modifier = Modifier.weight(1f).padding(bottom = 2.dp),
                            selected = genre == "Action",
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
