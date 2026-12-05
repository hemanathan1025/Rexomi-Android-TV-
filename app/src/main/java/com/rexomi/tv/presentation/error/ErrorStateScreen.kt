package com.rexomi.tv.presentation.error

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.core.theme.RexomiColors

@Composable
internal fun FailureStateScreen(
    title: String,
    message: String,
    retryLabel: String,
    backLabel: String,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(androidx.compose.ui.graphics.Color(0x29374631), RexomiColors.Background),
                    radius = 760f,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            NoConnectionMark(Modifier.size(96.dp))
            Spacer(Modifier.height(22.dp))
            Text(title, color = RexomiColors.Text, fontSize = 38.sp)
            Spacer(Modifier.height(12.dp))
            Text(message, color = RexomiColors.Text, fontSize = 18.sp)
            Spacer(Modifier.height(34.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FailureActionButtons(
                    retryLabel = retryLabel,
                    backLabel = backLabel,
                    onRetry = onRetry,
                    onBack = onBack,
                )
            }
        }
    }
}

@Composable
private fun FailureActionButtons(
    retryLabel: String,
    backLabel: String,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    val retryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { retryFocus.requestFocus() }
    TvActionButton(
        text = retryLabel,
        selected = true,
        focusRequester = retryFocus,
        onClick = onRetry,
    )
    TvActionButton(text = backLabel, onClick = onBack)
}

@Composable
private fun NoConnectionMark(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val color = RexomiColors.Accent
        val strokeWidth = 5.dp.toPx()
        val arcs = listOf(0.16f, 0.38f, 0.60f)
        arcs.forEach { inset ->
            val arcWidth = size.width * (1f - inset)
            val arcHeight = size.height * (1f - inset)
            drawArc(
                color = color,
                startAngle = 220f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset((size.width - arcWidth) / 2f, size.height * 0.08f + size.height * inset * 0.32f),
                size = Size(arcWidth, arcHeight),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        val slash = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.27f)
            lineTo(size.width * 0.72f, size.height * 0.73f)
        }
        drawPath(slash, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    }
}
