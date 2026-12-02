package com.rexomi.tv.core.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.tv.material3.Text
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun ScreenPlaceholder(screenName: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RexomiColors.Background),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = screenName,
            color = RexomiColors.Text,
        )
    }
}
