package com.rexomi.tv.presentation.filters

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun FiltersScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    var type by remember { mutableStateOf("All") }
    var genre by remember { mutableStateOf("Sci-Fi") }
    var year by remember { mutableStateOf("2026") }
    var rating by remember { mutableStateOf("7+") }
    var sort by remember { mutableStateOf("Popular") }
    val firstFocus = FocusRequester()
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { firstFocus.requestFocus() }
    TvPage {
        Column(Modifier.fillMaxSize().background(RexomiColors.Surface1, androidx.compose.foundation.shape.RoundedCornerShape(24.dp)).padding(34.dp)) {
            TvTopBar(title = "Filters", onBack = onBack)
            FilterRow("Type", listOf("All", "Movies", "Shows"), type, { type = it }, firstFocus)
            FilterRow("Genre", listOf("Action", "Drama", "Sci-Fi", "Comedy"), genre, { genre = it })
            FilterRow("Year", listOf("2026", "2025", "2020s", "2010s"), year, { year = it })
            FilterRow("Minimum rating", listOf("Any", "6+", "7+", "8+"), rating, { rating = it })
            FilterRow("Sort by", listOf("Popular", "Newest", "Top Rated"), sort, { sort = it })
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvActionButton("Apply", selected = true) { onNavigate(ScreenRoutes.Search) }
                TvActionButton("Reset") { type = "All"; genre = "Action"; year = "2026"; rating = "Any"; sort = "Popular" }
            }
        }
    }
}

@Composable
private fun FilterRow(label: String, values: List<String>, selected: String, onSelect: (String) -> Unit, firstFocus: FocusRequester? = null) {
    Column {
        Text(label, color = RexomiColors.Primary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            values.forEachIndexed { index, value ->
                TvChoice(value, selected == value, focusRequester = if (index == 0) firstFocus else null) { onSelect(value) }
            }
        }
        Spacer(Modifier.height(15.dp))
    }
}
