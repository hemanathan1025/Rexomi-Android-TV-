package com.rexomi.tv.presentation.emptyresults

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.components.controls.TvPage
import com.rexomi.tv.components.controls.TvTopBar
import com.rexomi.tv.core.navigation.ScreenRoutes
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun EmptyResultsScreen(onNavigate: (String) -> Unit = {}, onBack: () -> Unit = {}) {
    val clearFocus = remember { FocusRequester() }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { clearFocus.requestFocus() }
    TvPage {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            TvTopBar(onBack = onBack)
            Text("⌕", color = RexomiColors.Accent, fontSize = 70.sp, fontWeight = FontWeight.Light)
            Text("No results for ‘xyz’", color = RexomiColors.Text, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("Try a different title, or clear your filters.", color = RexomiColors.Primary, fontSize = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                TvActionButton("Clear Filter", selected = true, focusRequester = clearFocus) { onNavigate(ScreenRoutes.Search) }
                TvActionButton("New Search") { onNavigate(ScreenRoutes.Search) }
            }
        }
    }
}
